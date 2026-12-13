
package com.spendsmart.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmailService {

    private final RestClient restClient;
    private final String apiKey;
    private final String senderEmail;
    private final String appBaseUrl;

    public EmailService(
            @Value("${BREVO_API_KEY:}") String apiKey,
            @Value("${BREVO_SENDER_EMAIL:}") String senderEmail,
            @Value("${APP_BASE_URL:https://spendsmart-llut.onrender.com}") String appBaseUrl) {

        this.restClient = RestClient.create();
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.appBaseUrl = appBaseUrl;
    }

    public void sendPasswordResetEmail(String email, String token) {

        if (apiKey.isBlank() || senderEmail.isBlank()) {
            throw new IllegalStateException(
                    "Brevo API key or sender email is missing");
        }

        String resetLink = appBaseUrl
                + "/reset-password?token=" + token;

        Map<String, Object> payload = Map.of(
                "sender", Map.of(
                        "name", "SpendSmart",
                        "email", senderEmail),
                "to", List.of(
                        Map.of("email", email)),
                "subject", "SpendSmart - Password Reset",
                "textContent",
                "Hello,\n\n"
                        + "We received a request to reset your SpendSmart password.\n\n"
                        + "Click this link to reset your password:\n"
                        + resetLink + "\n\n"
                        + "This link expires in 30 minutes.\n\n"
                        + "If you did not request this, ignore this email.\n\n"
                        + "Regards,\nSpendSmart Team");

        restClient.post()
                .uri("https://api.brevo.com/v3/smtp/email")
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
