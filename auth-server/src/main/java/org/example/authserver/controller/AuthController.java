package org.example.authserver.controller;

import org.example.authserver.config.JwtProvider;
import org.example.authserver.domain.request.LoginRequest;
import org.example.authserver.domain.request.RegisterRequest;
import org.example.authserver.domain.response.LoginResponse;
import org.example.authserver.entity.Role;
import org.example.authserver.entity.User;
import org.example.authserver.exception.ResourceNotFoundException;
import org.example.authserver.repository.UserRepository;
import org.example.authserver.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        userService.registerUser(request);
        return ResponseEntity.ok("User registered successfully");
    }

//    Add login endpoint in AuthController
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String jwt = userService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(new LoginResponse(jwt));
    }

    @Autowired
    private JwtProvider jwtProvider;

    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtProvider.validateTokenAndGetUsername(token);
            return ResponseEntity.ok("Token is valid for user: " + username);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }
    }

    @Autowired
    private UserRepository userRepository;


    @GetMapping("/roles/{userId}")
    public ResponseEntity<Set<String>> getUserRoles(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with ID " + userId + " not found"));

        Set<String> roles = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());

        return ResponseEntity.ok(roles);
    }




}
