package com.sembunly.vype.modules.user.dto;

import com.sembunly.vype.modules.user.entity.User;
import com.sembunly.vype.modules.user.entity.UserSettings;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class UserDtos {
    private UserDtos() { }

    public record ProfileResponse(
            String displayName, String bio, String website, UUID avatarMediaId,
            String gender, LocalDate dateOfBirth, long followersCount,
            long followingCount, long postsCount) { }

    public record UserResponse(
            UUID id, String username, String email, User.Role role, User.Status status,
            Instant emailVerifiedAt, Instant lastLoginAt, Instant createdAt,
            ProfileResponse profile) { }

    public record PublicUserResponse(
            UUID id, String username, Instant createdAt, ProfileResponse profile) { }

    public record UpdateProfileRequest(
            @Size(min = 1, max = 100) String displayName,
            @Size(max = 150) String bio,
            Boolean clearBio,
            @Size(max = 500) @Pattern(regexp = "^https?://.*$", message = "website must use http or https") String website,
            Boolean clearWebsite,
            UUID avatarMediaId,
            Boolean clearAvatar,
            @Size(max = 30) String gender,
            Boolean clearGender,
            @Past LocalDate dateOfBirth,
            Boolean clearDateOfBirth) { }

    public record SettingsResponse(
            boolean privateAccount, boolean showOnlineStatus,
            UserSettings.Audience allowMessages, UserSettings.Audience allowStoryReplies,
            UserSettings.Audience allowComments, UserSettings.Theme theme, String language) { }

    public record UpdateSettingsRequest(
            Boolean privateAccount,
            Boolean showOnlineStatus,
            UserSettings.Audience allowMessages,
            UserSettings.Audience allowStoryReplies,
            UserSettings.Audience allowComments,
            UserSettings.Theme theme,
            @Pattern(regexp = "^[a-zA-Z]{2,3}(-[a-zA-Z]{2})?$") @Size(max = 10) String language) { }

    public record UpdateAccountRequest(
            @NotBlank String currentPassword,
            @Pattern(regexp = "^[a-zA-Z0-9._]{3,30}$") String username,
            @Email @Size(max = 254) String email) { }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 72) String newPassword) { }
}
