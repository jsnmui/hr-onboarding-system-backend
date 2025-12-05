package org.example.emailservice.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.emailservice.dto.SimpleEmailMessage;

public class SerializeUtil {

    private static ObjectMapper objectMapper = new ObjectMapper();

    public static SimpleEmailMessage deserializeToSimpleEMailMessage(String messageJson){

        SimpleEmailMessage mailMessage = null;
        try {
            mailMessage = objectMapper.readValue(messageJson, SimpleEmailMessage.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return mailMessage;
    }

    public static String serialize(SimpleEmailMessage message){

        String result = null;

        try {
            result = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        return result;
    }

}
