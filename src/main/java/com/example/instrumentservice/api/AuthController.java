package com.example.instrumentservice.api;

import com.example.instrumentservice.api.dto.AuthRequest;
import com.example.instrumentservice.api.dto.AuthResponse;
import com.example.instrumentservice.api.dto.RegisterRequest;
import com.example.instrumentservice.service.AuthService;
import com.example.instrumentservice.api.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing authentication endpoints. Registration and login
 * return a JWT token upon success.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        String token = authService.register(request.getName(), request.getEmail(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.of(new AuthResponse(token)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        String token = authService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.of(new AuthResponse(token)));
    }
}