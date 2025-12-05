package org.example.authserver.service;

import org.example.authserver.config.JwtProvider;
import org.example.authserver.domain.request.RegisterRequest;
import org.example.authserver.entity.RegistrationToken;
import org.example.authserver.entity.Role;
import org.example.authserver.entity.User;
import org.example.authserver.exception.ConflictException;
import org.example.authserver.exception.InvalidTokenException;
import org.example.authserver.repository.RegistrationTokenRepository;
import org.example.authserver.repository.RoleRepository;
import org.example.authserver.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class UserService {

    @Autowired
    private RegistrationTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RoleRepository roleRepository;



    public void registerUser(RegisterRequest request) {
        // 1. Validate token
        RegistrationToken token = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid token"));

        if (token.isExpired()) {
            throw new InvalidTokenException("Token is expired");
        }
        if (token.isUsed()) {
            throw new InvalidTokenException("Token has already been used");
        }
        if (!token.getEmail().equalsIgnoreCase(request.getEmail())) {
            throw new InvalidTokenException("Token does not match provided email");
        }

        System.out.println("DB Token: " + token.getToken());
        System.out.println("DB Email: " + token.getEmail());
        System.out.println("Token expired? " + token.isExpired());
        System.out.println("Token used? " + token.isUsed());


        // 2. Check if user already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ConflictException("Username already taken");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered");
        }

        // 3. Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActiveFlag(true); // maps to `active_flag` in DB
        user.setCreateDate(new Date());
        user.setLastModificationDate(new Date());

        // 4. Assign default EMPLOYEE role
        Role defaultRole = roleRepository.findByRoleName("EMPLOYEE")
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        user.getRoles().add(defaultRole);

        // 5. Save user
        userRepository.save(user);

        // 6. Mark token as used
        token.setUsed(true);
        tokenRepository.save(token);
    }


    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtProvider jwtProvider;

    @Scheduled(cron = "0 0 * * * *") // every hour
    @Transactional
    public void deleteExpiredTokens() {
        tokenRepository.deleteAllByExpiryDateBefore(new Date());
    }

    public String login(String username, String password) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Invalid username or password");
        }


        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        String role = user.getRoles().iterator().next().getRoleName(); // get 1st role

        Long id = user.getId();
        String actualUsername = user.getUsername(); // this will be embedded in the JWT

        return jwtProvider.generateToken(id, role, actualUsername);
    }

}
