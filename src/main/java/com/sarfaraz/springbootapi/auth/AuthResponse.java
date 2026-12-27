package com.sarfaraz.springbootapi.auth;

public record AuthResponse(String accessToken, String tokenType, long expiresInMs, String email, String role) {}
