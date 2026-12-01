package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.dto.response.*;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.enums.BookingStatus;
import com.chinhan.bookingroom.exception.AppException;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.mapper.BookingMapper;
import com.chinhan.bookingroom.repository.BookingRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatisticService {
    BookingRepository bookingRepository;
    BookingMapper bookingMapper;

    public CommonStatisticResponse calculator (List<Booking> bookings){
        int totalBooking = bookings.size();
        int totalBookingConfirm = (int) bookings.stream()
                .filter(c -> c.getStatus().equals(BookingStatus.CONFIRMED))
                .count();

        int totalBookingCancle = (int) bookings.stream()
                .filter(c -> c.getStatus().equals(BookingStatus.CANCELLED))
                .count();

        BigDecimal totalRevenue = bookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CommonStatisticResponse.builder()
                .totalBooking(totalBooking)
                .totalBookingConfirm(totalBookingConfirm)
                .totalBookingCancel(totalBookingCancle)
                .totalRevenue(totalRevenue)
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public DailyReportResponse statisticDaily(LocalDate date){
        List<Booking> bookings = bookingRepository.findAll();

        List<Booking> statisticBooking = bookings.stream()
                .filter(booking -> booking.getCreateAt().toLocalDate().equals(date))
                .collect(Collectors.toList());

       var calculatorStatistic = calculator(statisticBooking);

        return DailyReportResponse.builder()
                .date(date)
                .commonStatisticResponse(CommonStatisticResponse.builder()
                        .totalBooking(calculatorStatistic.getTotalBooking())
                        .totalBookingConfirm(calculatorStatistic.getTotalBookingConfirm())
                        .totalBookingCancel(calculatorStatistic.getTotalBookingCancel())
                        .totalRevenue(calculatorStatistic.getTotalRevenue())
                        .build())
                .bookings(statisticBooking.stream()
                        .map(booking -> bookingMapper.toBookingResponse(booking)).toList())
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public MonthReportResponse monthStatisticBooking(int month, int year){
        List<Booking> bookings = bookingRepository.findAll();

        List<Booking> statisticBooking = bookings.stream()
                .filter(sb -> sb.getCreateAt().getMonthValue() == month)
                .filter(sb -> sb.getCreateAt().getYear() == year)
                .toList();

        var calculatorStatistic = calculator(statisticBooking);

        return MonthReportResponse.builder()
                .month(month)
                .year(year)
                .commonStatisticResponse(CommonStatisticResponse.builder()
                        .totalBooking(calculatorStatistic.getTotalBooking())
                        .totalBookingConfirm(calculatorStatistic.getTotalBookingConfirm())
                        .totalBookingCancel(calculatorStatistic.getTotalBookingCancel())
                        .totalRevenue(calculatorStatistic.getTotalRevenue())
                        .build())
                .bookings(statisticBooking.stream()
                        .map(booking -> bookingMapper.toBookingResponse(booking)).toList())
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public YearReportResponse yearStatisticBooking(int year){
        List<Booking> bookings = bookingRepository.findAll();

        List<Booking> statisticBooking = bookings.stream()
                .filter(sb -> sb.getCreateAt().getYear() == year)
                .toList();

        var calculatorStatistic = calculator(statisticBooking);

        return YearReportResponse.builder()
                .year(year)
                .commonStatisticResponse(CommonStatisticResponse.builder()
                        .totalBooking(calculatorStatistic.getTotalBooking())
                        .totalBookingConfirm(calculatorStatistic.getTotalBookingConfirm())
                        .totalBookingCancel(calculatorStatistic.getTotalBookingCancel())
                        .totalRevenue(calculatorStatistic.getTotalRevenue())
                        .build())
                .bookings(statisticBooking.stream()
                        .map(booking -> bookingMapper.toBookingResponse(booking)).toList())
                .build();
    }

}
