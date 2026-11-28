package com.sembunly.vype.modules.social.dto;

import com.sembunly.vype.modules.social.entity.Follow;

import java.time.Instant;
import java.util.UUID;

public final class SocialDtos {
    private SocialDtos() { }

    public record UserSummary(
            UUID id,
            String username,
            String displayName,
            UUID avatarMediaId,
            boolean privateAccount,
            Follow.Status followStatus,
            boolean followsViewer) { }

    public record PublicProfileResponse(
            UUID id,
            String username,
            String displayName,
            String bio,
            String website,
            UUID avatarMediaId,
            long followersCount,
            long followingCount,
            long postsCount,
            boolean privateAccount,
            boolean canViewContent,
            Follow.Status followStatus,
            boolean followsViewer,
            Instant createdAt) { }

    public record FollowResponse(
            UUID id,
            UserSummary user,
            Follow.Status status,
            Instant acceptedAt,
            Instant createdAt) { }

    public record BlockResponse(UUID id, UserSummary user, Instant createdAt) { }
}
