package com.beaconfire.applicationservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/application/test")
public class TestSecurityController {

    @GetMapping("/auth")
    public ResponseEntity<String> testAuthentication(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok("Authenticated user: " + username);
    }

    @GetMapping("/role/hr")
    public ResponseEntity<String> testHR(Authentication authentication) {
        return ResponseEntity.ok("Only HR can access this. You are: " + authentication.getName());
    }

    @GetMapping("/role/employee")
    public ResponseEntity<String> testEmployee(Authentication authentication) {
        return ResponseEntity.ok("Only EMPLOYEE can access this. You are: " + authentication.getName());
    }
}
