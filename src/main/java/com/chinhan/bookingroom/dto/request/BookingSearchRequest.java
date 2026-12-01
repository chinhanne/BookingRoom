package com.chinhan.bookingroom.dto.request;

import com.chinhan.bookingroom.enums.BookingStatus;
import com.chinhan.bookingroom.enums.PaymentStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingSearchRequest {

    BookingStatus bookingStatus;
    PaymentStatus paymentStatus;

    LocalDateTime bookingDate;

    LocalDateTime fromDay;
    LocalDateTime toDay;

    String userId;
    String roomId;
}
