package org.example.authserver.service;

import org.example.authserver.config.JwtProvider;
import org.example.authserver.domain.request.RegisterRequest;
import org.example.authserver.entity.RegistrationToken;
import org.example.authserver.entity.Role;
import org.example.authserver.entity.User;
import org.example.authserver.repository.RegistrationTokenRepository;
import org.example.authserver.repository.RoleRepository;
import org.example.authserver.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private RegistrationTokenRepository tokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_validRequest_shouldSucceed() {
        // prepare a valid registration request
        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@example.com");
        request.setPassword("pass");
        request.setToken("abc123");

        // Mock a valid token (not expired, not used, and matches email)
        RegistrationToken token = new RegistrationToken();
        token.setToken("abc123");
        token.setEmail("john@example.com");
        token.setUsed(false);
        token.setExpiryDate(new Date(System.currentTimeMillis() + 10000)); // not expired

        Role role = new Role();
        role.setRoleName("EMPLOYEE");

        // Mock repository lookups and password encoding
        when(tokenRepository.findByToken("abc123")).thenReturn(Optional.of(token));
        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByRoleName("EMPLOYEE")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");

        // call registration method
        userService.registerUser(request);

        // Assert user is saved, token is updated
        verify(userRepository).save(any(User.class));
        verify(tokenRepository).save(token);
        assertTrue(token.isUsed());
    }

    @Test
    void login_validCredentials_shouldReturnToken() {
        String username = "john";
        String password = "pass";

        // create a mock user with a role
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        Role role = new Role();
        role.setRoleName("EMPLOYEE");
        user.getRoles().add(role);

        // Mock authentication and token generation
        when(authenticationManager.authenticate(any()))
                .thenReturn(mock(Authentication.class));
        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));
        when(jwtProvider.generateToken(1L, "EMPLOYEE", "john"))
                .thenReturn("mocked-jwt");


        // perform login
        String token = userService.login(username, password);

        // returned token matches mocked JWT
        assertEquals("mocked-jwt", token);
    }

    @Test
    void deleteExpiredTokens_shouldCallDelete() {
        // invoke method that deletes expired tokens
        userService.deleteExpiredTokens();

        // verify delete method on token repository is called
        verify(tokenRepository).deleteAllByExpiryDateBefore(any(Date.class));
    }
}
