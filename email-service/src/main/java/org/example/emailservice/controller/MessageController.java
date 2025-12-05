package org.example.emailservice.controller;

import org.example.emailservice.dto.SimpleEmailMessage;
import org.example.emailservice.util.SerializeUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/message")
public class MessageController {

    @PostMapping("/serialize")
    public ResponseEntity<String> serializeMessage(@RequestBody SimpleEmailMessage message) {
        try {
            String serializedMessage = SerializeUtil.serialize(message);
            return ResponseEntity.ok(serializedMessage);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to serialize message: " + e.getMessage());
        }
    }
}
