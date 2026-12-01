package com.chinhan.bookingroom.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommonStatisticResponse {
    int totalBooking = 0;
    int totalBookingConfirm = 0;
    int totalBookingCancel = 0;
    BigDecimal totalRevenue = BigDecimal.ZERO;
}