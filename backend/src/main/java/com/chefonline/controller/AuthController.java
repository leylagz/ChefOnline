package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.auth.AuthResponse;
import com.chefonline.dto.auth.LoginRequest;
import com.chefonline.dto.auth.RegisterRequest;
import com.chefonline.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ApiResponse.success(
                "Registration successful",
                authService.register(request)
        );
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ApiResponse.success(
                "Login successful",
                authService.login(request)
        );
    }
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ApiResponse<Map<String, String>> me(
            Authentication authentication) {

        return ApiResponse.success(
                "Authenticated user",
                Map.of("email", authentication.getName())
        );
    }
}
