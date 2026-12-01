package com.chinhan.bookingroom.controller;

import com.chinhan.bookingroom.dto.ApiResponse;
import com.chinhan.bookingroom.dto.response.VNPAYPaymentsResponse;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.service.BookingService;
import com.chinhan.bookingroom.service.VNPAYPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class VnPayController {
    VNPAYPaymentService paymentService;
    BookingService bookingService;

    @GetMapping("/vn-pay")
    public ApiResponse<VNPAYPaymentsResponse> pay(HttpServletRequest request, Booking booking) {
        String transactionId = request.getParameter("vnp_TxnRef");
        return ApiResponse.<VNPAYPaymentsResponse>builder()
                .result(paymentService.createVnPayPayment(request,transactionId, booking))
                .build();
    }

//    @GetMapping("/vn-pay-callback")
//    public void payCallbackHandler(HttpServletRequest request, HttpServletResponse response) throws IOException {
//        boolean paymentSuccessful = bookingService.payCallbackHandler(request);
//
//        if (paymentSuccessful) {
//            // Chuyển hướng đến trang thanh toán thành công
//            response.sendRedirect("http://localhost:3000/pay_success");
//        } else {
//            // Chuyển hướng đến trang thanh toán thất bại
//            response.sendRedirect("http://localhost:3000/pay_failure");
//        }
//    }

    @GetMapping("/vn-pay-callback")
    public void payCallbackHandler(HttpServletRequest request, HttpServletResponse response) throws IOException {
        boolean paymentSuccessful = bookingService.payCallbackHandler(request);

        response.setContentType("text/html;charset=UTF-8");
        if (paymentSuccessful) {
            response.getWriter().write("<h2>Thanh toán thành công</h2>");
        } else {
            response.getWriter().write("<h2>Thanh toán thất bại</h2>");
        }
    }

}