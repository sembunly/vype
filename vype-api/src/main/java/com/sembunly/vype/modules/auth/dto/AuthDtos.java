package com.sembunly.vype.modules.auth.dto;

import com.sembunly.vype.modules.auth.entity.UserDevice;
import com.sembunly.vype.modules.user.dto.UserDtos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() { }

    public record RegisterRequest(
            @NotBlank @Pattern(regexp = "^[a-zA-Z0-9._]{3,30}$") String username,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 100) String displayName) { }

    public record DeviceRequest(
            @NotBlank @Size(max = 255) String installationId,
            @Size(max = 100) String deviceName,
            @NotNull UserDevice.Platform platform,
            @Size(max = 30) String appVersion,
            String fcmToken) { }

    public record LoginRequest(
            @NotBlank @Size(max = 254) String identifier,
            @NotBlank String password,
            @NotNull @Valid DeviceRequest device) { }

    public record RefreshRequest(@NotBlank String refreshToken) { }
    public record LogoutRequest(@NotBlank String refreshToken) { }
    public record TokenRequest(@NotBlank String token) { }
    public record EmailRequest(@NotBlank @Email @Size(max = 254) String email) { }

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8, max = 72) String newPassword) { }

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn,
            UserDtos.UserResponse user) { }

    public record MessageResponse(String message) { }
}
