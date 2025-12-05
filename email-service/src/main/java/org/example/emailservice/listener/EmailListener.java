package org.example.emailservice.listener;

import lombok.RequiredArgsConstructor;
import org.example.emailservice.dto.SimpleEmailMessage;
import org.example.emailservice.util.SerializeUtil;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailListener implements MessageListener {
    private final JavaMailSender emailSender;

    @Override
    public void onMessage(Message message) {
        String messageContent = new String(message.getBody());
        SimpleEmailMessage mailMessage;
        try {
            mailMessage = SerializeUtil.deserializeToSimpleEMailMessage(messageContent);
        } catch (Exception e) {
            System.out.println("Email failed, will be dead-lettered: " + e);
            throw new AmqpRejectAndDontRequeueException("Sending failed", e);
        }

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setTo(mailMessage.getTo());
        simpleMailMessage.setSubject(mailMessage.getSubject());
        simpleMailMessage.setText(mailMessage.getBody());

        emailSender.send(simpleMailMessage);
    }
}
