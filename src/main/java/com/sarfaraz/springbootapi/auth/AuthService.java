package com.sarfaraz.springbootapi.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users=users; this.passwordEncoder=passwordEncoder; this.jwtService=jwtService;
    }
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email=request.email().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
        AppUser user=users.save(new AppUser(request.fullName().trim(),email,passwordEncoder.encode(request.password())));
        return response(user);
    }
    @Transactional(readOnly=true)
    public AuthResponse login(LoginRequest request) {
        AppUser user=users.findByEmailIgnoreCase(request.email().trim()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!passwordEncoder.matches(request.password(),user.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        return response(user);
    }
    private AuthResponse response(AppUser user) { return new AuthResponse(jwtService.generateToken(user),"Bearer",jwtService.getExpirationMs(),user.getUsername(),user.getRole()); }
}
