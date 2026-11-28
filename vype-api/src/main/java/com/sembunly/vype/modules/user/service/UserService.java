package com.sembunly.vype.modules.user.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.modules.auth.repository.*;
import com.sembunly.vype.modules.auth.service.AuthService;
import com.sembunly.vype.modules.user.dto.UserDtos;
import com.sembunly.vype.modules.user.entity.*;
import com.sembunly.vype.modules.user.mapper.UserMapper;
import com.sembunly.vype.modules.user.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final UserSettingsRepository settings;
    private final RefreshTokenRepository refreshTokens;
    private final UserDeviceRepository devices;
    private final PasswordEncoder passwords;
    private final UserMapper mapper;
    private final AuthService auth;

    public UserService(UserRepository users, UserProfileRepository profiles, UserSettingsRepository settings,
                       RefreshTokenRepository refreshTokens, UserDeviceRepository devices,
                       PasswordEncoder passwords, UserMapper mapper, AuthService auth) {
        this.users = users;
        this.profiles = profiles;
        this.settings = settings;
        this.refreshTokens = refreshTokens;
        this.devices = devices;
        this.passwords = passwords;
        this.mapper = mapper;
        this.auth = auth;
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse me(UUID userId) {
        return mapper.toUser(requiredUser(userId), requiredProfile(userId));
    }

    @Transactional(readOnly = true)
    public UserDtos.PublicUserResponse publicProfile(String username) {
        User user = users.findByUsernameIgnoreCase(username)
                .filter(u -> u.getActive() == 1 && u.getDeletedAt() == null && u.getStatus() == User.Status.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        return mapper.toPublicUser(user, requiredProfile(user.getId()));
    }

    @Transactional
    public UserDtos.UserResponse updateProfile(UUID userId, UserDtos.UpdateProfileRequest request) {
        User user = requiredUser(userId);
        UserProfile profile = requiredProfile(userId);
        if (request.displayName() != null) {
            if (request.displayName().isBlank())
                throw ApiException.badRequest("INVALID_DISPLAY_NAME", "Display name must not be blank");
            profile.setDisplayName(request.displayName().trim());
        }
        if (Boolean.TRUE.equals(request.clearBio())) profile.setBio(null);
        else if (request.bio() != null) profile.setBio(trimToNull(request.bio()));
        if (Boolean.TRUE.equals(request.clearWebsite())) profile.setWebsite(null);
        else if (request.website() != null) profile.setWebsite(trimToNull(request.website()));
        if (Boolean.TRUE.equals(request.clearAvatar())) profile.setAvatarMediaId(null);
        else if (request.avatarMediaId() != null) profile.setAvatarMediaId(request.avatarMediaId());
        if (Boolean.TRUE.equals(request.clearGender())) profile.setGender(null);
        else if (request.gender() != null) profile.setGender(trimToNull(request.gender()));
        if (Boolean.TRUE.equals(request.clearDateOfBirth())) profile.setDateOfBirth(null);
        else if (request.dateOfBirth() != null) profile.setDateOfBirth(request.dateOfBirth());
        return mapper.toUser(user, profile);
    }

    @Transactional(readOnly = true)
    public UserDtos.SettingsResponse getSettings(UUID userId) {
        requiredUser(userId);
        return mapper.toSettings(requiredSettings(userId));
    }

    @Transactional
    public UserDtos.SettingsResponse updateSettings(UUID userId, UserDtos.UpdateSettingsRequest request) {
        requiredUser(userId);
        UserSettings value = requiredSettings(userId);
        if (request.privateAccount() != null) value.setPrivateAccount(request.privateAccount());
        if (request.showOnlineStatus() != null) value.setShowOnlineStatus(request.showOnlineStatus());
        if (request.allowMessages() != null) value.setAllowMessages(request.allowMessages());
        if (request.allowStoryReplies() != null) value.setAllowStoryReplies(request.allowStoryReplies());
        if (request.allowComments() != null) value.setAllowComments(request.allowComments());
        if (request.theme() != null) value.setTheme(request.theme());
        if (request.language() != null) value.setLanguage(request.language().toLowerCase(Locale.ROOT));
        return mapper.toSettings(value);
    }

    @Transactional
    public UserDtos.UserResponse updateAccount(UUID userId, UserDtos.UpdateAccountRequest request) {
        User user = requiredUser(userId);
        if (!passwords.matches(request.currentPassword(), user.getPasswordHash()))
            throw ApiException.badRequest("INVALID_PASSWORD", "Current password is incorrect");
        if (request.username() != null && !request.username().equalsIgnoreCase(user.getUsername())) {
            if (users.existsByUsernameIgnoreCase(request.username()))
                throw ApiException.conflict("USERNAME_TAKEN", "Username is already in use");
            user.setUsername(request.username().trim());
        }
        if (request.email() != null) {
            String email = request.email().trim().toLowerCase(Locale.ROOT);
            if (!email.equalsIgnoreCase(user.getEmail())) {
                if (users.existsByEmailIgnoreCase(email))
                    throw ApiException.conflict("EMAIL_TAKEN", "Email is already in use");
                user.setEmail(email);
                user.setEmailVerifiedAt(null);
                user.setStatus(User.Status.PENDING);
                Instant now = Instant.now();
                refreshTokens.revokeAllForUser(userId, now);
                devices.revokeAllForUser(userId, now);
                auth.sendVerificationFor(user);
            }
        }
        return mapper.toUser(user, requiredProfile(userId));
    }

    @Transactional
    public void changePassword(UUID userId, UserDtos.ChangePasswordRequest request) {
        User user = requiredUser(userId);
        if (!passwords.matches(request.currentPassword(), user.getPasswordHash()))
            throw ApiException.badRequest("INVALID_PASSWORD", "Current password is incorrect");
        AuthService.validatePassword(request.newPassword());
        if (passwords.matches(request.newPassword(), user.getPasswordHash()))
            throw ApiException.badRequest("PASSWORD_UNCHANGED", "New password must be different");
        user.setPasswordHash(passwords.encode(request.newPassword()));
        Instant now = Instant.now();
        refreshTokens.revokeAllForUser(userId, now);
        devices.revokeAllForUser(userId, now);
    }

    @Transactional
    public void softDelete(UUID userId) {
        User user = requiredUser(userId);
        Instant now = Instant.now();
        user.setStatus(User.Status.DEACTIVATED);
        user.setDeletedAt(now);
        user.setActive((short) 0);
        refreshTokens.revokeAllForUser(userId, now);
        devices.revokeAllForUser(userId, now);
    }

    private User requiredUser(UUID id) {
        return users.findById(id).filter(User::isUsable)
                .orElseThrow(() -> ApiException.notFound("User not found"));
    }

    private UserProfile requiredProfile(UUID id) {
        return profiles.findById(id).orElseThrow(() -> new IllegalStateException("User profile is missing"));
    }

    private UserSettings requiredSettings(UUID id) {
        return settings.findById(id).orElseThrow(() -> new IllegalStateException("User settings are missing"));
    }

    private static String trimToNull(String value) { return value.isBlank() ? null : value.trim(); }
}
