package org.example.authserver.service;

import org.example.authserver.entity.Role;
import org.example.authserver.entity.User;
import org.example.authserver.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldReturnUserDetails() {

        // create a mock user with a role
        User user = new User();
        user.setUsername("john");
        user.setPassword("secret");
        user.setActiveFlag(true);

        Role role = new Role();
        role.setRoleName("EMPLOYEE");
        user.getRoles().add(role);

        // Mock repository to return the user when searched by username
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

        // load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername("john");

        // verify the returned details match expectations
        assertEquals("john", userDetails.getUsername());
        assertEquals("secret", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void loadUserByUsername_shouldThrow_whenUserNotFound() {
        // simulate no user found for given username
        when(userRepository.findByUsername("notfound")).thenReturn(Optional.empty());

        // service should throw exception when user is not found
        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("notfound");
        });
    }
}
