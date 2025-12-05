package com.beaconfire.applicationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void sendEmail(String to, String subject, String body) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("to", new String[]{to});
            message.put("subject", subject);
            message.put("body", body);

            String jsonPayload = objectMapper.writeValueAsString(message);

            rabbitTemplate.convertAndSend("emailExchange", "email", jsonPayload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email message via RabbitMQ", e);
        }
    }
}
