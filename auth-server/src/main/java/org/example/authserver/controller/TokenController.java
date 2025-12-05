package org.example.authserver.controller;

import org.example.authserver.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/token")
public class TokenController {

    @Autowired
    private TokenService tokenService;

    // Call this to generate + email a registration token
    @PostMapping("/send")
    public ResponseEntity<String> sendToken(@RequestParam String email) {
        String token = tokenService.createAndSendToken(email);
        return ResponseEntity.ok("Registration token sent to " + email + ": " + token);
    }
}
