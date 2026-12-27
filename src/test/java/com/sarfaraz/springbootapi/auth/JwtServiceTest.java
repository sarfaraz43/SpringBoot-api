package com.sarfaraz.springbootapi.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "U3ByaW5nQm9vdEFwaURldi1vbmx5LXNlY3JldC1rZXktMzI=";

    @Test
    void generatedTokenContainsUserEmailAndCanBeValidated() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000L);
        AppUser user = new AppUser("Test User", "test@example.com", "encoded-password");

        String token = jwtService.generateToken(user);

        assertEquals("test@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
        assertEquals(3_600_000L, jwtService.getExpirationMs());
    }

    @Test
    void tokenForDifferentUserIsNotValid() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000L);
        AppUser owner = new AppUser("Owner", "owner@example.com", "encoded-password");
        AppUser anotherUser = new AppUser("Other", "other@example.com", "encoded-password");

        String token = jwtService.generateToken(owner);

        assertFalse(jwtService.isTokenValid(token, anotherUser));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000L);
        AppUser user = new AppUser("Test User", "test@example.com", "encoded-password");
        String token = jwtService.generateToken(user);

        String tamperedToken = token.substring(0, token.length() - 2) + "xx";

        assertThrows(RuntimeException.class, () -> jwtService.extractUsername(tamperedToken));
    }
}
