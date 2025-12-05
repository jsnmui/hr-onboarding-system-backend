package org.example.authserver.service;
import static org.mockito.Mockito.*;
import org.example.authserver.repository.RegistrationTokenRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    private RegistrationTokenRepository tokenRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private TokenService tokenService;

    @Test
    void createAndSendToken_success() {
        String email = "test@example.com";

        // mock token count to allow new token creation
        when(tokenRepository.countByEmailAndUsedFalseAndExpiryDateAfter(eq(email), any(Date.class)))
                .thenReturn(0L);

        // Allow saving the generated token
        when(tokenRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        // generate and send token
        String token = tokenService.createAndSendToken(email);

        // token is not null and message is sent to RabbitMQ
        assertNotNull(token);
        Mockito.verify(rabbitTemplate, times(1)).convertAndSend(eq("emailExchange"), eq("email"), anyString());
    }

    @Test
    void createAndSendToken_tooManyTokens_shouldThrow() {
        String email = "test@example.com";
        // simulate 3 existing active tokens for the email
        when(tokenRepository.countByEmailAndUsedFalseAndExpiryDateAfter(eq(email), any(Date.class)))
                .thenReturn(3L);

        // method should throw an error and not send/save anything
        assertThrows(ResponseStatusException.class, () -> {
            tokenService.createAndSendToken(email);
        });

        // Verify that no token saved if limit is exceeded
        Mockito.verify(tokenRepository, never()).save(any());
    }
}
