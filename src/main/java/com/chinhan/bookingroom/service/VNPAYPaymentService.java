package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.configuration.VnPayConfig;
import com.chinhan.bookingroom.dto.response.VNPAYPaymentsResponse;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.entity.User;
import com.chinhan.bookingroom.exception.AppException;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.repository.UserRepository;
import com.chinhan.bookingroom.utils.VnPayUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VNPAYPaymentService {
    VnPayConfig vnPayConfig;
    UserRepository userRepository;

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        return userRepository.findById(authentication.getName()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    public VNPAYPaymentsResponse createVnPayPayment(HttpServletRequest request, String transactionId, Booking booking) {
        User user = getAuthenticatedUser();

        BigDecimal totalPrice = booking.getTotalPrice().multiply(BigDecimal.valueOf(100));
        String amount = totalPrice.toBigInteger().toString();
        String bankCode = "NCB";

        Map<String, String> vnpParamsMap = vnPayConfig.getVNPayConfig(transactionId);
        vnpParamsMap.put("vnp_Amount", amount);
        vnpParamsMap.put("vnp_BankCode", bankCode);
        vnpParamsMap.put("vnp_IpAddr", VnPayUtils.getIpAddress(request));

        //build query url
        String queryUrl = VnPayUtils.getPaymentURL(vnpParamsMap, true);
        String hashData = VnPayUtils.getPaymentURL(vnpParamsMap, false);
        String vnpSecureHash = VnPayUtils.hmacSHA512(vnPayConfig.getSecretKey(), hashData);
        queryUrl += "&vnp_SecureHash=" + vnpSecureHash;
        String paymentUrl = vnPayConfig.getVnp_PayUrl()+ "?" + queryUrl;
        return VNPAYPaymentsResponse.builder()
                .code("ok")
                .message("Thành công")
                .paymentUrl(paymentUrl).build();
    }
}
