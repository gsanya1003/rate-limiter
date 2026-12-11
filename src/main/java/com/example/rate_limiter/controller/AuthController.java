package com.example.rate_limiter.controller;

import com.example.rate_limiter.service.RedisAuthService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RedisAuthService authService;

    public AuthController(RedisAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody AuthRequest request) {
        validateCredentials(request);
        String normalizedUser = request.username().trim().toLowerCase();
        String userId = authService.register(normalizedUser, request.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "userId", userId,
                        "username", normalizedUser
                ));
    }

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody AuthRequest request) {
        validateCredentials(request);
        String token = authService.login(request.username(), request.password());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "tokenType", "Bearer"
        ));
    }

    private void validateCredentials(AuthRequest request) {
        if (request == null
                || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("Username and password are required");
        }
    }

    public record AuthRequest(String username, String password) {}
}