package com.sembunly.vype.modules.auth.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.common.util.TokenHashing;
import com.sembunly.vype.modules.auth.dto.AuthDtos;
import com.sembunly.vype.modules.auth.entity.*;
import com.sembunly.vype.modules.auth.repository.*;
import com.sembunly.vype.modules.user.entity.*;
import com.sembunly.vype.modules.user.mapper.UserMapper;
import com.sembunly.vype.modules.user.repository.*;
import com.sembunly.vype.security.jwt.JwtService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private static final String GENERIC_RECOVERY_MESSAGE =
            "If an eligible account exists, an email has been sent";

    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final UserSettingsRepository settings;
    private final UserDeviceRepository devices;
    private final RefreshTokenRepository refreshTokens;
    private final EmailVerificationTokenRepository verificationTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final ApplicationEventPublisher events;
    private final UserMapper mapper;
    private final String dummyPasswordHash;

    public AuthService(UserRepository users, UserProfileRepository profiles, UserSettingsRepository settings,
                       UserDeviceRepository devices, RefreshTokenRepository refreshTokens,
                       EmailVerificationTokenRepository verificationTokens,
                       PasswordResetTokenRepository resetTokens, PasswordEncoder passwords,
                       JwtService jwt, ApplicationEventPublisher events, UserMapper mapper) {
        this.users = users;
        this.profiles = profiles;
        this.settings = settings;
        this.devices = devices;
        this.refreshTokens = refreshTokens;
        this.verificationTokens = verificationTokens;
        this.resetTokens = resetTokens;
        this.passwords = passwords;
        this.jwt = jwt;
        this.events = events;
        this.mapper = mapper;
        this.dummyPasswordHash = passwords.encode(TokenHashing.randomToken());
    }

    @Transactional
    public AuthDtos.MessageResponse register(AuthDtos.RegisterRequest request) {
        validatePassword(request.password());
        String username = request.username().trim();
        String email = normalizeEmail(request.email());
        if (users.existsByUsernameIgnoreCase(username))
            throw ApiException.conflict("USERNAME_TAKEN", "Username is already in use");
        if (users.existsByEmailIgnoreCase(email))
            throw ApiException.conflict("EMAIL_TAKEN", "Email is already in use");

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwords.encode(request.password()));
        users.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setDisplayName(request.displayName().trim());
        profiles.save(profile);

        UserSettings userSettings = new UserSettings();
        userSettings.setUser(user);
        settings.save(userSettings);

        sendNewVerification(user);
        return new AuthDtos.MessageResponse("Registration successful. Check your email to verify the account");
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String identifier = request.identifier().trim();
        User user = identifier.contains("@")
                ? users.findByEmailIgnoreCase(normalizeEmail(identifier)).orElse(null)
                : users.findByUsernameIgnoreCase(identifier).orElse(null);
        if (user == null) {
            passwords.matches(request.password(), dummyPasswordHash);
            throw ApiException.unauthorized("Invalid credentials");
        }
        if (!passwords.matches(request.password(), user.getPasswordHash()))
            throw ApiException.unauthorized("Invalid credentials");
        if (user.getActive() != 1 || user.getDeletedAt() != null || user.getStatus() == User.Status.DEACTIVATED)
            throw ApiException.unauthorized("Invalid credentials");
        if (user.getStatus() == User.Status.PENDING)
            throw ApiException.forbidden("Email verification is required");
        if (user.getStatus() == User.Status.SUSPENDED)
            throw ApiException.forbidden("Account is suspended");

        UserDevice device = upsertDevice(user, request.device());
        user.setLastLoginAt(Instant.now());
        return issueTokens(user, device, UUID.randomUUID());
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthDtos.AuthResponse refresh(String rawToken) {
        RefreshToken current = refreshTokens.findForUpdateByTokenHash(TokenHashing.sha256(rawToken))
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        Instant now = Instant.now();
        if (current.getRevokedAt() != null || current.getReplacedBy() != null) {
            refreshTokens.revokeFamily(current.getTokenFamilyId(), now);
            throw ApiException.unauthorized("Refresh token reuse detected");
        }
        if (!current.getExpiresAt().isAfter(now)) {
            current.setRevokedAt(now);
            throw ApiException.unauthorized("Refresh token has expired");
        }
        User user = current.getUser();
        if (!user.isUsable()) {
            current.setRevokedAt(now);
            throw ApiException.unauthorized("Account is unavailable");
        }

        String nextRaw = TokenHashing.randomToken();
        RefreshToken next = newRefreshToken(user, current.getDevice(), current.getTokenFamilyId(), nextRaw);
        refreshTokens.saveAndFlush(next);
        current.setRevokedAt(now);
        current.setReplacedBy(next);
        if (current.getDevice() != null) current.getDevice().setLastActiveAt(now);
        UserProfile profile = requiredProfile(user.getId());
        return new AuthDtos.AuthResponse(jwt.createAccessToken(user), nextRaw, "Bearer",
                jwt.accessTtlSeconds(), mapper.toUser(user, profile));
    }

    @Transactional
    public void logout(String rawToken) {
        refreshTokens.findForUpdateByTokenHash(TokenHashing.sha256(rawToken)).ifPresent(token -> {
            if (token.getRevokedAt() == null) token.setRevokedAt(Instant.now());
        });
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        EmailVerificationToken token = verificationTokens.findForUpdateByTokenHash(TokenHashing.sha256(rawToken))
                .orElseThrow(() -> ApiException.badRequest("INVALID_TOKEN", "Invalid verification token"));
        Instant now = Instant.now();
        if (token.getVerifiedAt() != null || !token.getExpiresAt().isAfter(now))
            throw ApiException.badRequest("INVALID_TOKEN", "Verification token is expired or already used");
        User user = token.getUser();
        if (user.getActive() != 1 || !user.getEmail().equalsIgnoreCase(token.getEmail()))
            throw ApiException.badRequest("INVALID_TOKEN", "Invalid verification token");
        token.setVerifiedAt(now);
        user.setEmailVerifiedAt(now);
        user.setStatus(User.Status.ACTIVE);
        verificationTokens.invalidateForUser(user.getId(), now);
    }

    @Transactional
    public AuthDtos.MessageResponse resendVerification(String email) {
        users.findByEmailIgnoreCase(normalizeEmail(email)).ifPresent(user -> {
            if (user.getActive() == 1 && user.getEmailVerifiedAt() == null && user.getStatus() == User.Status.PENDING)
                sendNewVerification(user);
        });
        return new AuthDtos.MessageResponse(GENERIC_RECOVERY_MESSAGE);
    }

    @Transactional
    public AuthDtos.MessageResponse forgotPassword(String email) {
        users.findByEmailIgnoreCase(normalizeEmail(email)).ifPresent(user -> {
            if (user.isUsable()) {
                Instant now = Instant.now();
                resetTokens.invalidateForUser(user.getId(), now);
                String raw = TokenHashing.randomToken();
                PasswordResetToken token = new PasswordResetToken();
                token.setUser(user);
                token.setTokenHash(TokenHashing.sha256(raw));
                token.setExpiresAt(now.plusSeconds(30 * 60));
                resetTokens.save(token);
                events.publishEvent(new AuthMailEvent(AuthMailEvent.Type.RESET_PASSWORD, user.getEmail(), raw));
            }
        });
        return new AuthDtos.MessageResponse(GENERIC_RECOVERY_MESSAGE);
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest request) {
        validatePassword(request.newPassword());
        PasswordResetToken token = resetTokens.findForUpdateByTokenHash(TokenHashing.sha256(request.token()))
                .orElseThrow(() -> ApiException.badRequest("INVALID_TOKEN", "Invalid password reset token"));
        Instant now = Instant.now();
        if (token.getUsedAt() != null || !token.getExpiresAt().isAfter(now) || !token.getUser().isUsable())
            throw ApiException.badRequest("INVALID_TOKEN", "Password reset token is expired or already used");
        token.getUser().setPasswordHash(passwords.encode(request.newPassword()));
        token.setUsedAt(now);
        resetTokens.invalidateForUser(token.getUser().getId(), now);
        refreshTokens.revokeAllForUser(token.getUser().getId(), now);
    }

    private AuthDtos.AuthResponse issueTokens(User user, UserDevice device, UUID family) {
        String raw = TokenHashing.randomToken();
        refreshTokens.save(newRefreshToken(user, device, family, raw));
        return new AuthDtos.AuthResponse(jwt.createAccessToken(user), raw, "Bearer", jwt.accessTtlSeconds(),
                mapper.toUser(user, requiredProfile(user.getId())));
    }

    private RefreshToken newRefreshToken(User user, UserDevice device, UUID family, String raw) {
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setDevice(device);
        token.setTokenFamilyId(family);
        token.setTokenHash(TokenHashing.sha256(raw));
        token.setExpiresAt(jwt.refreshExpiry());
        return token;
    }

    private UserDevice upsertDevice(User user, AuthDtos.DeviceRequest request) {
        UserDevice device = devices.findByUserIdAndInstallationId(user.getId(), request.installationId())
                .orElseGet(UserDevice::new);
        device.setUser(user);
        device.setInstallationId(request.installationId());
        device.setDeviceName(trimToNull(request.deviceName()));
        device.setPlatform(request.platform());
        device.setAppVersion(trimToNull(request.appVersion()));
        device.setFcmToken(trimToNull(request.fcmToken()));
        device.setLastActiveAt(Instant.now());
        device.setRevokedAt(null);
        return devices.save(device);
    }

    private void sendNewVerification(User user) {
        Instant now = Instant.now();
        verificationTokens.invalidateForUser(user.getId(), now);
        String raw = TokenHashing.randomToken();
        EmailVerificationToken token = new EmailVerificationToken();
        token.setUser(user);
        token.setEmail(user.getEmail());
        token.setTokenHash(TokenHashing.sha256(raw));
        token.setExpiresAt(now.plusSeconds(24 * 60 * 60));
        verificationTokens.save(token);
        events.publishEvent(new AuthMailEvent(AuthMailEvent.Type.VERIFY_EMAIL, user.getEmail(), raw));
    }

    public void sendVerificationFor(User user) {
        sendNewVerification(user);
    }

    private UserProfile requiredProfile(UUID userId) {
        return profiles.findById(userId).orElseThrow(() -> new IllegalStateException("User profile is missing"));
    }

    public static void validatePassword(String password) {
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.length() < 8 || bytes > 72)
            throw ApiException.badRequest("INVALID_PASSWORD", "Password must be at least 8 characters and at most 72 UTF-8 bytes");
    }

    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
