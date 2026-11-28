package com.sembunly.vype.modules.auth.controller;

import com.sembunly.vype.modules.auth.dto.AuthDtos;
import com.sembunly.vype.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    ResponseEntity<AuthDtos.MessageResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(request));
    }

    @PostMapping("/login")
    AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return auth.login(request);
    }

    @PostMapping("/refresh")
    AuthDtos.AuthResponse refresh(@Valid @RequestBody AuthDtos.RefreshRequest request) {
        return auth.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@Valid @RequestBody AuthDtos.LogoutRequest request) {
        auth.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email")
    AuthDtos.MessageResponse verifyEmail(@Valid @RequestBody AuthDtos.TokenRequest request) {
        auth.verifyEmail(request.token());
        return new AuthDtos.MessageResponse("Email verified successfully");
    }

    @PostMapping("/resend-verification")
    AuthDtos.MessageResponse resendVerification(@Valid @RequestBody AuthDtos.EmailRequest request) {
        return auth.resendVerification(request.email());
    }

    @PostMapping("/forgot-password")
    AuthDtos.MessageResponse forgotPassword(@Valid @RequestBody AuthDtos.EmailRequest request) {
        return auth.forgotPassword(request.email());
    }

    @PostMapping("/reset-password")
    AuthDtos.MessageResponse resetPassword(@Valid @RequestBody AuthDtos.ResetPasswordRequest request) {
        auth.resetPassword(request);
        return new AuthDtos.MessageResponse("Password reset successfully");
    }
}
