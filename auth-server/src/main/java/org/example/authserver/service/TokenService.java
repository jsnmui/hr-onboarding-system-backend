package org.example.authserver.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.authserver.entity.RegistrationToken;
import org.example.authserver.repository.RegistrationTokenRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class TokenService {

    @Autowired
    private RegistrationTokenRepository tokenRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String createAndSendToken(String email) {
        // Check limit: only allow 3 active tokens per email
        long activeTokenCount = tokenRepository.countByEmailAndUsedFalseAndExpiryDateAfter(
                email, new Date());

        if (activeTokenCount >= 3) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Too many active tokens sent to this email. Please use one or wait for expiry.");
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, error.get("error"));
        }


        // 1. Generate token
        String token = UUID.randomUUID().toString();

        // 2. Set expiry: 15 minutes from now
        Date expiryDate = new Date(System.currentTimeMillis() + 15 * 60 * 1000);

        // 3. Save token to DB
        RegistrationToken registrationToken = new RegistrationToken();
        registrationToken.setToken(token);
        registrationToken.setEmail(email);
        registrationToken.setExpiryDate(expiryDate);
        registrationToken.setUsed(false);
        tokenRepository.save(registrationToken);

        // 4. Prepare email payload
        String subject = "Your Registration Token";
        String registrationLink = "http://localhost:5173/register?token=" + token;
        String body = "Here is your registration token: " + token +
                "\n\nClick here to register: " + registrationLink +
                "\n\nThis link expires in 15 minutes.";

        try {
            String jsonPayload = objectMapper.writeValueAsString(new EmailMessage(email, subject, body));

            // 5. Send to RabbitMQ
            rabbitTemplate.convertAndSend("emailExchange", "email", jsonPayload);

            return token;
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email message via RabbitMQ", e);
        }
    }

    // Inner class for RabbitMQ email format
    static class EmailMessage {
        public String[] to;
        public String subject;
        public String body;

        public EmailMessage(String email, String subject, String body) {
            this.to = new String[] { email };
            this.subject = subject;
            this.body = body;
        }
    }
}
