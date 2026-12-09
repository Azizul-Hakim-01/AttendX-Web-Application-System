package com.attendance.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(
            String recipientEmail,
            String recipientName,
            String resetUrl) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("AttendX - Password Reset Request");

        message.setText(
                "Hello " + recipientName + ",\n\n"
                + "We received a request to reset your AttendX password.\n\n"
                + "Click the link below to set a new password:\n"
                + resetUrl + "\n\n"
                + "IMPORTANT:\n"
                + "- This link expires after 3 minutes.\n"
                + "- This link can only be used once.\n"
                + "- If you did not request this reset, you can ignore this email.\n\n"
                + "Regards,\n"
                + "AttendX Team"
        );

        mailSender.send(message);
    }
}
