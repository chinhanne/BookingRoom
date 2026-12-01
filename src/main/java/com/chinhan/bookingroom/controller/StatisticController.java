package com.chinhan.bookingroom.controller;

import com.chinhan.bookingroom.dto.ApiResponse;
import com.chinhan.bookingroom.dto.PageResponse;
import com.chinhan.bookingroom.dto.request.BookingRequest;
import com.chinhan.bookingroom.dto.request.LockRequest;
import com.chinhan.bookingroom.dto.response.*;
import com.chinhan.bookingroom.service.BookingService;
import com.chinhan.bookingroom.service.StatisticService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/statistic_booking")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatisticController {
    StatisticService statisticService;

    @GetMapping("/daily")
    public ApiResponse<DailyReportResponse> getDailyStatistic(@RequestParam LocalDate date){
        return ApiResponse.<DailyReportResponse>builder()
                .result(statisticService.statisticDaily(date))
                .build();
    }

    @GetMapping("/month")
    public ApiResponse<MonthReportResponse> getMonthStatistic(@RequestParam int month, @RequestParam int year){
        return ApiResponse.<MonthReportResponse>builder()
                .result(statisticService.monthStatisticBooking(month, year))
                .build();
    }

    @GetMapping("/year")
    public ApiResponse<YearReportResponse> getYearStatistic(@RequestParam int year){
        return ApiResponse.<YearReportResponse>builder()
                .result(statisticService.yearStatisticBooking(year))
                .build();
    }
}
