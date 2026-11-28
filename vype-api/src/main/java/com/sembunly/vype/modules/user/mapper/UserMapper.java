package com.sembunly.vype.modules.user.mapper;

import com.sembunly.vype.modules.user.dto.UserDtos;
import com.sembunly.vype.modules.user.entity.*;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDtos.ProfileResponse toProfile(UserProfile profile) {
        return new UserDtos.ProfileResponse(profile.getDisplayName(), profile.getBio(), profile.getWebsite(),
                profile.getAvatarMediaId(), profile.getGender(), profile.getDateOfBirth(),
                profile.getFollowersCount(), profile.getFollowingCount(), profile.getPostsCount());
    }

    public UserDtos.UserResponse toUser(User user, UserProfile profile) {
        return new UserDtos.UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                user.getStatus(), user.getEmailVerifiedAt(), user.getLastLoginAt(), user.getCreatedAt(), toProfile(profile));
    }

    public UserDtos.PublicUserResponse toPublicUser(User user, UserProfile profile) {
        return new UserDtos.PublicUserResponse(user.getId(), user.getUsername(), user.getCreatedAt(), toProfile(profile));
    }

    public UserDtos.SettingsResponse toSettings(UserSettings settings) {
        return new UserDtos.SettingsResponse(settings.isPrivateAccount(), settings.isShowOnlineStatus(),
                settings.getAllowMessages(), settings.getAllowStoryReplies(), settings.getAllowComments(),
                settings.getTheme(), settings.getLanguage());
    }
}
