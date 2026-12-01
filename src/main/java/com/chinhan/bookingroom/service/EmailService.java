package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.dto.request.EmailMessageRequest;
import com.chinhan.bookingroom.entity.Booking;
import com.chinhan.bookingroom.enums.EmailStatus;
import com.chinhan.bookingroom.exception.AppException;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.repository.BookingRepository;
import com.chinhan.bookingroom.utils.FormatUtils;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import com.chinhan.bookingroom.configuration.RabbitConfig;
import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailService {
    BookingRepository bookingRepository;
    JavaMailSender javaMailSender;

    @RabbitListener(queues = RabbitConfig.BOOKING_EMAIL_QUEUE)
    @Transactional
    public void handleEmailService(EmailMessageRequest request){
        Booking booking = bookingRepository.findById(request.getBookingId()).orElseThrow(() ->
                new AppException(ErrorCode.BOOKING_NOT_EXISTED));

        // neu da gui roi thi bo qua
        if(booking.getEmailStatus() == EmailStatus.SUCCESS){
            return;
        }

        try {
            byte[] pdf = buildPdf(booking);

            sendEmail(booking, pdf);
            booking.setEmailStatus(EmailStatus.SUCCESS);
            bookingRepository.saveAndFlush(booking);

        }catch (Exception e){
            booking.setEmailStatus(EmailStatus.FAILED);
            bookingRepository.saveAndFlush(booking);
        }
    }

    private byte[] buildPdf(Booking booking) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            String checkIn = FormatUtils.formatDateTime(booking.getCheckIn());
            String checkOut = FormatUtils.formatDateTime(booking.getCheckOut());
            String totalPrice = FormatUtils.formatMoney(booking.getTotalPrice());

            doc.open();
            doc.add(new Paragraph("HÓA ĐƠN BOOKING"));
            doc.add(new Paragraph("Mã: " + booking.getTransactionId()));
            doc.add(new Paragraph("Khách: " + booking.getUser().getUsername()));
            doc.add(new Paragraph("Phòng: " + booking.getRoom().getCode()));
            doc.add(new Paragraph("Thời gian nhận phòng: " + checkIn));
            doc.add(new Paragraph("Thời gian trả phòng: " + checkOut));
            doc.add(new Paragraph("Tổng: " + totalPrice + " VND"));
            doc.close();

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Tạo PDF lỗi", e);
        }
    }

    private void sendEmail(Booking booking, byte[] pdf) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();

        // true = multipart (để đính kèm file)
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(booking.getUser().getEmail());
        helper.setSubject("Xác nhận Booking #" + booking.getTransactionId());
        helper.setText(buildMailBody(booking), true);

        helper.addAttachment("invoice_" + booking.getTransactionId() + ".pdf",
                new ByteArrayResource(pdf));

        javaMailSender.send(message);
    }

    private String buildMailBody(Booking booking) {
        String checkIn = FormatUtils.formatDateTime(booking.getCheckIn());
        String checkOut = FormatUtils.formatDateTime(booking.getCheckOut());
        String totalPrice = FormatUtils.formatMoney(booking.getTotalPrice());
        return "<h3>Xin chào " + booking.getUser().getUsername() + "</h3>"
                + "<p>Cảm ơn bạn đã đặt phòng. Mã: <b>" + booking.getTransactionId() + "</b></p>"
                + "<p>Thời gian nhận phòng: " + checkIn + "- Thời gian nhận phòng: " + checkOut + "</p>"
                + "<p>Tổng tiền: <b>" + totalPrice + " VND</b></p>"
                + "<p>Hóa đơn đính kèm trong file PDF.</p>";
    }
}
