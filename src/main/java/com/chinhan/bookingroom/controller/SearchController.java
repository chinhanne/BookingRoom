package com.chinhan.bookingroom.controller;

import com.chinhan.bookingroom.dto.ApiResponse;
import com.chinhan.bookingroom.dto.request.BookingSearchRequest;
import com.chinhan.bookingroom.dto.request.RoomSearchRequest;
import com.chinhan.bookingroom.dto.response.BookingResponse;
import com.chinhan.bookingroom.dto.response.RoomResponse;
import com.chinhan.bookingroom.service.SearchBookingService;
import com.chinhan.bookingroom.service.SearchRoomService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/search")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SearchController {
    SearchBookingService searchBookingService;
    SearchRoomService searchRoomService;

    @PostMapping("/room")
    public ApiResponse<List<RoomResponse>> searchRooms(@RequestBody RoomSearchRequest request){
        return ApiResponse.<List<RoomResponse>>builder()
                .result(searchRoomService.searchAvailableRooms(request))
                .build();
    }

    @PostMapping("/booking")
    public ApiResponse<List<BookingResponse>> searchBookings(@RequestBody BookingSearchRequest request){
        return ApiResponse.<List<BookingResponse>>builder()
                .result(searchBookingService.searchBookingRooms(request))
                .build();
    }
}
