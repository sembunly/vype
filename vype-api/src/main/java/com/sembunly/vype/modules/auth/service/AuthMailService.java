package com.sembunly.vype.modules.auth.service;

import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class AuthMailService {
    private static final Logger log = LoggerFactory.getLogger(AuthMailService.class);
    private final JavaMailSender sender;
    private final String from;
    private final String publicBaseUrl;

    public AuthMailService(JavaMailSender sender,
                           @Value("${app.mail.from:no-reply@vype.local}") String from,
                           @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.sender = sender;
        this.from = from;
        this.publicBaseUrl = publicBaseUrl;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(AuthMailEvent event) {
        if (event.type() == AuthMailEvent.Type.VERIFY_EMAIL) sendVerification(event.email(), event.token());
        else sendPasswordReset(event.email(), event.token());
    }

    private void sendVerification(String email, String token) {
        send(email, "Verify your VYPE email",
                "Verify your account using this token:\n\n" + token +
                        "\n\nAPI: " + publicBaseUrl + "/api/v1/auth/verify-email");
    }

    private void sendPasswordReset(String email, String token) {
        send(email, "Reset your VYPE password",
                "Reset your password using this token:\n\n" + token +
                        "\n\nAPI: " + publicBaseUrl + "/api/v1/auth/reset-password");
    }

    private void send(String recipient, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
        } catch (MailException ex) {
            // Account state remains valid if the mail provider is temporarily unavailable.
            log.error("Unable to send authentication email to {}", recipient, ex);
        }
    }
}
