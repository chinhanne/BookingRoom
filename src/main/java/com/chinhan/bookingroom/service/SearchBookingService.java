package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.dto.request.BookingSearchRequest;
import com.chinhan.bookingroom.dto.request.RoomSearchRequest;
import com.chinhan.bookingroom.dto.response.BookingResponse;
import com.chinhan.bookingroom.dto.response.RoomResponse;
import com.chinhan.bookingroom.entity.Amenity;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.entity.Room;
import com.chinhan.bookingroom.enums.BookingStatus;
import com.chinhan.bookingroom.mapper.BookingMapper;
import com.chinhan.bookingroom.mapper.RoomMapper;
import com.chinhan.bookingroom.repository.BookingRepository;
import com.chinhan.bookingroom.repository.RoomRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SearchBookingService {
    BookingRepository bookingRepository;
    BookingMapper bookingMapper;

    private boolean matchBookingStatus(Booking booking, BookingSearchRequest request){
        if(request.getBookingStatus() == null){
            return true;
        }
        return booking.getStatus() == request.getBookingStatus();
    }

    private boolean matchPaymentStatus(Booking booking, BookingSearchRequest request){
        if(request.getPaymentStatus() == null){
            return true;
        }
        return booking.getPaymentStatus() == request.getPaymentStatus();
    }

    private boolean matchUser(Booking booking, BookingSearchRequest request) {
        if(request.getUserId() == null){
            return true;
        }
        return booking.getUser().getId().equals(request.getUserId());
    }

    private boolean matchRoom(Booking booking, BookingSearchRequest request) {
        if(request.getRoomId() == null){
            return true;
        }
        return booking.getRoom().getId().equals(request.getRoomId());
    }

    private boolean matchDateRange(Booking booking, BookingSearchRequest request) {

        if (request.getFromDay() == null && request.getToDay() == null) {
            return true;
        }

        LocalDateTime bookingDate = booking.getCreateAt();
        if (bookingDate == null) {
            return false;
        }

        if (request.getFromDay() != null && bookingDate.isBefore(request.getFromDay())) {
            return false;
        }

        if (request.getToDay() != null && bookingDate.isAfter(request.getToDay())) {
            return false;
        }

        return true;
    }

    public List<BookingResponse> searchBookingRooms(BookingSearchRequest request){
        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .filter(b -> matchBookingStatus(b, request))
                .filter(b -> matchPaymentStatus(b, request))
                .filter(b -> matchUser(b, request))
                .filter(b -> matchRoom(b, request))
                .filter(r -> matchDateRange(r, request))
                .map(b -> bookingMapper.toBookingResponse(b)).toList();

    }
}
