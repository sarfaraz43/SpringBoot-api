package com.sarfaraz.springbootapi.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private AppUserRepository users;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        users = mock(AppUserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(users, passwordEncoder, jwtService);
    }

    @Test
    void registerCreatesUserWithNormalizedEmailAndReturnsToken() {
        RegisterRequest request = new RegisterRequest(" Test User ", "TEST@EXAMPLE.COM", "password123");
        when(users.existsByEmailIgnoreCase("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(AppUser.class))).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3_600_000L);

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.accessToken());
        assertEquals("test@example.com", response.email());
        assertEquals("USER", response.role());
        verify(users).save(argThat(user -> user.getUsername().equals("test@example.com")
                && user.getFullName().equals("Test User")
                && user.getPassword().equals("encoded-password")));
    }

    @Test
    void registerRejectsExistingEmail() {
        when(users.existsByEmailIgnoreCase("test@example.com")).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> authService.register(new RegisterRequest("Test", "test@example.com", "password123")));
        verify(users, never()).save(any(AppUser.class));
    }

    @Test
    void loginReturnsUnauthorizedForUnknownEmail() {
        when(users.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("missing@example.com", "password123")));

        assertEquals(401, exception.getStatusCode().value());
    }

    @Test
    void loginReturnsTokenWhenPasswordMatches() {
        AppUser user = new AppUser("Test User", "test@example.com", "encoded-password");
        when(users.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3_600_000L);

        AuthResponse response = authService.login(new LoginRequest("test@example.com", "password123"));

        assertEquals("jwt-token", response.accessToken());
        assertEquals("test@example.com", response.email());
    }
}
