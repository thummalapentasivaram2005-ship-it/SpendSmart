
package com.spendsmart.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String email, String token) {

        String resetLink =
                "http://localhost:8080/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setFrom(System.getenv("MAIL_USERNAME"));
        message.setSubject("SpendSmart - Password Reset");
        message.setText(
                "Hello,\n\n" +
                "We received a request to reset your SpendSmart password.\n\n" +
                "Click the link below to reset your password:\n" +
                resetLink + "\n\n" +
                "This link expires in 30 minutes.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Regards,\nSpendSmart Team"
        );

        mailSender.send(message);
    }
}
