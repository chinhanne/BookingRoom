package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.configuration.RabbitConfig;
import com.chinhan.bookingroom.dto.PageResponse;
import com.chinhan.bookingroom.dto.request.BookingRequest;
import com.chinhan.bookingroom.dto.request.EmailMessageRequest;
import com.chinhan.bookingroom.dto.request.LockRequest;
import com.chinhan.bookingroom.dto.response.BookingResponse;
import com.chinhan.bookingroom.dto.response.LockResponse;
import com.chinhan.bookingroom.dto.response.VNPAYPaymentsResponse;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.entity.RedisRoomLock;
import com.chinhan.bookingroom.entity.Room;
import com.chinhan.bookingroom.entity.User;
import com.chinhan.bookingroom.enums.BookingStatus;
import com.chinhan.bookingroom.enums.PaymentMethod;
import com.chinhan.bookingroom.enums.PaymentStatus;
import com.chinhan.bookingroom.exception.AppException;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.mapper.BookingMapper;
import com.chinhan.bookingroom.repository.*;
import com.chinhan.bookingroom.utils.VnPayUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    BookingRepository bookingRepository;
    LockRoomRepository lockRoomRepository;
    RoomRepository roomRepository;
    BookingMapper bookingMapper;
    UserRepository userRepository;
    VNPAYPaymentService vnpayPaymentService;
    RabbitTemplate rabbitTemplate;

    long LOCK_TTL = 600; // 10p

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);

        }

        return authentication.getName(); // id user
    }

    public boolean checkAvailability(String roomId, LocalDateTime checkIn, LocalDateTime checkOut){
        try {
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new AppException(ErrorCode.ROOM_NOT_EXISTED));

            List<Booking> bookings = bookingRepository.findByRoomAndCheckOutAfterAndCheckInBefore(room, checkIn, checkOut);
            if (!bookings.isEmpty()) return false;

            List<RedisRoomLock> locks = lockRoomRepository.findByRoomId(roomId);

            boolean isAvailable = locks.stream().noneMatch(lock -> !(checkOut.isBefore(lock.getCheckIn()) ||
                    checkIn.isAfter(lock.getCheckOut())));

            return isAvailable; // true neu khong co lock nao trung / false phong dang lock
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    public LockResponse createLock(LockRequest request, String userId){
        var lock = bookingMapper.toLock(request);
        lock.setUserId(userId);
        lock.setTtl(LOCK_TTL);

        if(!checkAvailability(lock.getRoomId(), lock.getCheckIn(), lock.getCheckOut()))
            throw new AppException(ErrorCode.ROOM_LOCKING);

        return bookingMapper.toLockResponse(lockRoomRepository.save(lock));
    }


    @Transactional
    public BookingResponse booking(BookingRequest request, HttpServletRequest httpRequest){
        String currentUserId = getCurrentUserId();

        RedisRoomLock lock = lockRoomRepository.findById(request.getLockId()).orElseThrow(() ->
                new AppException(ErrorCode.LOCK_NOT_EXISTED));

        if(!lock.getUserId().equals(currentUserId))
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        if (lock.getTtl() <= 0) {
            throw new AppException(ErrorCode.LOCK_EXPIRED);
        }

        Room room = roomRepository.findById(lock.getRoomId()).orElseThrow(() ->
                new AppException(ErrorCode.ROOM_NOT_EXISTED));

        User user = userRepository.findById(currentUserId).orElseThrow(() ->
                new AppException(ErrorCode.USER_NOT_EXISTED));

        long days = ChronoUnit.DAYS.between(lock.getCheckIn().toLocalDate(),lock.getCheckOut().toLocalDate());

        if(room.getPrice() == null){
            throw new AppException(ErrorCode.PRICE_NOT_NULL);
        }

        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));
        String transactionId = VnPayUtils.generateTransactionIdWithDate(8);

        Booking booking = Booking.builder()
                .room(room)
                .user(user)
                .checkIn(lock.getCheckIn())
                .checkOut(lock.getCheckOut())
                .totalPrice(totalPrice)
                .transactionId(transactionId)
                .build();

        if(request.getPaymentMethod() == PaymentMethod.VNPAY){
            VNPAYPaymentsResponse vnpayPaymentsResponse = vnpayPaymentService.createVnPayPayment(httpRequest, transactionId, booking);
            booking.setPaymentMethod(PaymentMethod.VNPAY);
            booking.setPaymentStatus(PaymentStatus.PENDING);
            booking.setStatus(BookingStatus.PENDING);
            bookingRepository.saveAndFlush(booking);
            publishEmailAfterCommit(booking);
            deleteLock(lock.getLockId());

            BookingResponse bookingResponse = bookingMapper.toBookingResponse(booking);
            bookingResponse.setPaymentUrl(vnpayPaymentsResponse.getPaymentUrl());
            return bookingResponse;
        }

        booking.setPaymentMethod(PaymentMethod.CASH);
        booking.setPaymentStatus(PaymentStatus.UNPAID);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.saveAndFlush(booking);
        publishEmailAfterCommit(booking);
        deleteLock(lock.getLockId());
        return bookingMapper.toBookingResponse(booking);
    }

    @Transactional
    public void deleteLock(String lockId) {
        lockRoomRepository.deleteById(lockId);
    }


    public void cancleBooking(String lockId){
        lockRoomRepository.deleteById(lockId);
    }

    public PageResponse<BookingResponse> getHistoryBookingByUser(int page, int size){
        var user = getCurrentUserId();

        Sort sort = Sort.by("id").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);



        Page<Booking> bookings = bookingRepository.findByUserId(user, pageable);
        if (bookings.isEmpty()){
            throw new AppException(ErrorCode.USER_HAVENT_BOOKING);
        }
        var data = bookings.getContent().stream().map(bookingMapper::toBookingResponse).toList();
        return PageResponse.<BookingResponse>builder()
                .currentPage(page)
                .pageSize(size)
                .totalPage(bookings.getTotalPages())
                .totalElement(bookings.getTotalElements())
                .data(data)
                .build();
    }

    public boolean payCallbackHandler(HttpServletRequest request) {
        String status = request.getParameter("vnp_ResponseCode");
        String bookingId = request.getParameter("vnp_TxnRef");

        Booking booking = bookingRepository.findByTransactionId(bookingId).orElseThrow(() ->
                new AppException(ErrorCode.BOOKING_NOT_EXISTED));

        if ("00".equals(status)) {
            booking.setPaymentStatus(PaymentStatus.SUCCESS);
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.saveAndFlush(booking);
            return true;
        }else{
            booking.setPaymentStatus(PaymentStatus.FAILED);
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.saveAndFlush(booking);
            return false;
        }
    }

    private void publishEmailAfterCommit(Booking booking) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                EmailMessageRequest msg = new EmailMessageRequest(booking.getId(), booking.getUser().getEmail());
                rabbitTemplate.convertAndSend(RabbitConfig.BOOKING_EMAIL_QUEUE, msg);
            }
        });
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<BookingResponse> getAllBooking(int page, int size){
        Sort sort = Sort.by("createAt").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        var pageData = bookingRepository.findAll(pageable);
        return PageResponse.<BookingResponse>builder()
                .currentPage(page)
                .pageSize(size)
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent().stream().map(bookingMapper::toBookingResponse).toList())
                .build();
    }

    public BookingResponse getBookingById(String id){
        var booking = bookingRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));
        return bookingMapper.toBookingResponse(booking);
    }
}
