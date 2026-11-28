package com.sembunly.vype.modules.social.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.social.dto.SocialDtos;
import com.sembunly.vype.modules.social.entity.*;
import com.sembunly.vype.modules.social.repository.*;
import com.sembunly.vype.modules.user.entity.*;
import com.sembunly.vype.modules.user.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SocialService {
    private static final int MAX_PAGE_SIZE = 100;

    private record RelationState(Follow.Status outgoing, boolean incoming) { }

    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final UserSettingsRepository settings;
    private final SocialUserRepository socialUsers;
    private final FollowRepository follows;
    private final BlockRepository blocks;

    public SocialService(UserRepository users, UserProfileRepository profiles, UserSettingsRepository settings,
                         SocialUserRepository socialUsers, FollowRepository follows, BlockRepository blocks) {
        this.users = users;
        this.profiles = profiles;
        this.settings = settings;
        this.socialUsers = socialUsers;
        this.follows = follows;
        this.blocks = blocks;
    }

    @Transactional
    public SocialDtos.FollowResponse follow(UUID actorId, UUID targetId) {
        rejectSelf(actorId, targetId, "You cannot follow yourself");
        Map<UUID, User> locked = lockActiveUsers(actorId, targetId);
        if (blocks.existsBetween(actorId, targetId))
            throw ApiException.forbidden("Following is unavailable for this user");
        if (follows.findPairForUpdate(actorId, targetId).isPresent())
            throw ApiException.conflict("FOLLOW_EXISTS", "A follow relationship already exists");

        User actor = locked.get(actorId);
        User target = locked.get(targetId);
        UserSettings targetSettings = requiredSettings(targetId);
        Follow follow = new Follow();
        follow.setFollower(actor);
        follow.setFollowing(target);
        if (targetSettings.isPrivateAccount()) {
            follow.setStatus(Follow.Status.PENDING);
        } else {
            accept(follow, Instant.now());
        }
        follows.save(follow);
        return toFollowResponse(follow, targetId, actorId);
    }

    @Transactional
    public void unfollow(UUID actorId, UUID targetId) {
        rejectSelf(actorId, targetId, "You cannot unfollow yourself");
        lockActiveUsers(actorId, targetId);
        follows.findPairForUpdate(actorId, targetId).ifPresent(this::removeFollow);
    }

    @Transactional
    public SocialDtos.FollowResponse acceptRequest(UUID ownerId, UUID requestId) {
        Follow candidate = follows.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Follow request not found"));
        if (!candidate.getFollowing().getId().equals(ownerId))
            throw ApiException.notFound("Follow request not found");
        lockActiveUsers(ownerId, candidate.getFollower().getId());
        Follow request = follows.findOwnedRequestForUpdate(requestId, ownerId)
                .orElseThrow(() -> ApiException.notFound("Follow request not found"));
        if (request.getStatus() != Follow.Status.PENDING)
            throw ApiException.conflict("REQUEST_PROCESSED", "Follow request has already been processed");
        UUID followerId = request.getFollower().getId();
        if (blocks.existsBetween(ownerId, followerId))
            throw ApiException.forbidden("Follow request is unavailable");
        accept(request, Instant.now());
        return toFollowResponse(request, followerId, ownerId);
    }

    @Transactional
    public void rejectRequest(UUID ownerId, UUID requestId) {
        Follow candidate = follows.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Follow request not found"));
        if (!candidate.getFollowing().getId().equals(ownerId))
            throw ApiException.notFound("Follow request not found");
        lockActiveUsers(ownerId, candidate.getFollower().getId());
        Follow request = follows.findOwnedRequestForUpdate(requestId, ownerId)
                .orElseThrow(() -> ApiException.notFound("Follow request not found"));
        if (request.getStatus() != Follow.Status.PENDING)
            throw ApiException.conflict("REQUEST_PROCESSED", "Follow request has already been processed");
        follows.delete(request);
    }

    @Transactional
    public SocialDtos.BlockResponse block(UUID actorId, UUID targetId) {
        rejectSelf(actorId, targetId, "You cannot block yourself");
        Map<UUID, User> locked = lockActiveUsers(actorId, targetId);
        if (blocks.existsByBlockerIdAndBlockedId(actorId, targetId))
            throw ApiException.conflict("BLOCK_EXISTS", "User is already blocked");

        follows.findBetween(actorId, targetId).forEach(this::removeFollow);
        Block block = new Block();
        block.setBlocker(locked.get(actorId));
        block.setBlocked(locked.get(targetId));
        blocks.save(block);
        return new SocialDtos.BlockResponse(block.getId(),
                summary(locked.get(targetId), actorId, Map.of()), block.getCreatedAt());
    }

    @Transactional
    public void unblock(UUID actorId, UUID targetId) {
        rejectSelf(actorId, targetId, "You cannot unblock yourself");
        lockActiveUsers(actorId, targetId);
        blocks.findByBlockerIdAndBlockedId(actorId, targetId).ifPresent(blocks::delete);
    }

    @Transactional(readOnly = true)
    public SocialDtos.PublicProfileResponse profile(String username, UUID viewerId) {
        User target = users.findByUsernameIgnoreCase(username)
                .filter(User::isUsable)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        if (viewerId != null && blocks.existsBetween(viewerId, target.getId()))
            throw ApiException.notFound("User not found");

        UserProfile profile = requiredProfile(target.getId());
        UserSettings targetSettings = requiredSettings(target.getId());
        Follow viewerFollow = viewerId == null ? null : follows.findByFollowerIdAndFollowingId(viewerId, target.getId()).orElse(null);
        boolean owner = target.getId().equals(viewerId);
        boolean acceptedFollower = viewerFollow != null && viewerFollow.getStatus() == Follow.Status.ACCEPTED;
        boolean canView = !targetSettings.isPrivateAccount() || owner || acceptedFollower;
        boolean followsViewer = viewerId != null && follows.existsByFollowerIdAndFollowingIdAndStatus(
                target.getId(), viewerId, Follow.Status.ACCEPTED);

        return new SocialDtos.PublicProfileResponse(target.getId(), target.getUsername(), profile.getDisplayName(),
                canView ? profile.getBio() : null, canView ? profile.getWebsite() : null,
                profile.getAvatarMediaId(), profile.getFollowersCount(), profile.getFollowingCount(),
                canView ? profile.getPostsCount() : 0, targetSettings.isPrivateAccount(), canView,
                viewerFollow == null ? null : viewerFollow.getStatus(), followsViewer, target.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public PageResponse<SocialDtos.UserSummary> search(UUID viewerId, String query, int page, int size) {
        String normalized = requireQuery(query);
        Page<User> result = socialUsers.searchVisible(viewerId, normalized,
                pageRequest(page, size, Sort.by(Sort.Direction.ASC, "username")
                        .and(Sort.by(Sort.Direction.ASC, "id"))));
        Map<UUID, RelationState> relations = relationMap(viewerId, result.getContent());
        Map<UUID, UserProfile> profileMap = profileMap(result.getContent());
        Map<UUID, UserSettings> settingMap = settingMap(result.getContent());
        return PageResponse.from(result, user -> summary(user, viewerId, relations,
                profileMap.get(user.getId()), settingMap.get(user.getId())));
    }

    @Transactional(readOnly = true)
    public PageResponse<SocialDtos.UserSummary> followers(UUID viewerId, UUID targetId, int page, int size) {
        requireListAccess(viewerId, targetId);
        Page<Follow> result = follows.findVisibleFollowers(targetId, viewerId, Follow.Status.ACCEPTED,
                pageRequest(page, size, Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))));
        return userPage(result, Follow::getFollower, viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<SocialDtos.UserSummary> following(UUID viewerId, UUID targetId, int page, int size) {
        requireListAccess(viewerId, targetId);
        Page<Follow> result = follows.findVisibleFollowing(targetId, viewerId, Follow.Status.ACCEPTED,
                pageRequest(page, size, Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))));
        return userPage(result, Follow::getFollowing, viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<SocialDtos.FollowResponse> requests(UUID ownerId, int page, int size) {
        requiredActiveUser(ownerId);
        Page<Follow> result = follows.findPendingRequests(ownerId, Follow.Status.PENDING,
                pageRequest(page, size, Sort.unsorted()));
        List<User> requesters = result.getContent().stream().map(Follow::getFollower).toList();
        Map<UUID, UserProfile> profileMap = profileMap(requesters);
        Map<UUID, UserSettings> settingMap = settingMap(requesters);
        Map<UUID, RelationState> relations = relationMap(ownerId, requesters);
        return PageResponse.from(result, follow -> new SocialDtos.FollowResponse(follow.getId(),
                summary(follow.getFollower(), ownerId, relations, profileMap.get(follow.getFollower().getId()),
                        settingMap.get(follow.getFollower().getId())), follow.getStatus(),
                follow.getAcceptedAt(), follow.getCreatedAt()));
    }

    @Transactional(readOnly = true)
    public PageResponse<SocialDtos.BlockResponse> blockedUsers(UUID ownerId, int page, int size) {
        requiredActiveUser(ownerId);
        Page<Block> result = blocks.findVisibleBlocks(ownerId,
                pageRequest(page, size, Sort.unsorted()));
        List<User> blocked = result.getContent().stream().map(Block::getBlocked).toList();
        Map<UUID, UserProfile> profileMap = profileMap(blocked);
        Map<UUID, UserSettings> settingMap = settingMap(blocked);
        return PageResponse.from(result, block -> new SocialDtos.BlockResponse(block.getId(),
                summary(block.getBlocked(), ownerId, Map.of(), profileMap.get(block.getBlocked().getId()),
                        settingMap.get(block.getBlocked().getId())), block.getCreatedAt()));
    }

    private PageResponse<SocialDtos.UserSummary> userPage(Page<Follow> source,
                                                           Function<Follow, User> selector, UUID viewerId) {
        List<User> pageUsers = source.getContent().stream().map(selector).toList();
        Map<UUID, RelationState> relations = relationMap(viewerId, pageUsers);
        Map<UUID, UserProfile> profileMap = profileMap(pageUsers);
        Map<UUID, UserSettings> settingMap = settingMap(pageUsers);
        return PageResponse.from(source, follow -> {
            User user = selector.apply(follow);
            return summary(user, viewerId, relations, profileMap.get(user.getId()), settingMap.get(user.getId()));
        });
    }

    @Transactional
    public void removeAllRelationshipsForUser(UUID userId) {
        socialUsers.lockUsers(List.of(userId));
        List<Follow> relationships = follows.findAllForUser(userId);
        relationships.forEach(this::removeFollow);
        blocks.deleteAll(blocks.findAllForUser(userId));
    }

    private void requireListAccess(UUID viewerId, UUID targetId) {
        User target = requiredActiveUser(targetId);
        if (blocks.existsBetween(viewerId, targetId)) throw ApiException.notFound("User not found");
        if (!viewerId.equals(targetId) && requiredSettings(targetId).isPrivateAccount()
                && !follows.existsByFollowerIdAndFollowingIdAndStatus(viewerId, targetId, Follow.Status.ACCEPTED))
            throw ApiException.forbidden("This account is private");
    }

    private void accept(Follow follow, Instant now) {
        follow.setStatus(Follow.Status.ACCEPTED);
        follow.setAcceptedAt(now);
        requireUpdated(profiles.incrementFollowing(follow.getFollower().getId()));
        requireUpdated(profiles.incrementFollowers(follow.getFollowing().getId()));
    }

    private void removeFollow(Follow follow) {
        if (follow.getStatus() == Follow.Status.ACCEPTED) {
            profiles.decrementFollowing(follow.getFollower().getId());
            profiles.decrementFollowers(follow.getFollowing().getId());
        }
        follows.delete(follow);
    }

    private static void requireUpdated(int updated) {
        if (updated != 1) throw new IllegalStateException("User profile is missing");
    }

    private Map<UUID, User> lockActiveUsers(UUID first, UUID second) {
        List<User> locked = socialUsers.lockUsers(List.of(first, second));
        if (locked.size() != 2 || locked.stream().anyMatch(user -> !user.isUsable()))
            throw ApiException.notFound("User not found");
        return locked.stream().collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private User requiredActiveUser(UUID id) {
        return users.findById(id).filter(User::isUsable).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    private UserProfile requiredProfile(UUID id) {
        return profiles.findById(id).orElseThrow(() -> new IllegalStateException("User profile is missing"));
    }

    private UserSettings requiredSettings(UUID id) {
        return settings.findById(id).orElseThrow(() -> new IllegalStateException("User settings are missing"));
    }

    private SocialDtos.FollowResponse toFollowResponse(Follow follow, UUID userId, UUID viewerId) {
        User user = follow.getFollower().getId().equals(userId) ? follow.getFollower() : follow.getFollowing();
        return new SocialDtos.FollowResponse(follow.getId(), summary(user, viewerId, relationMap(viewerId, List.of(user))),
                follow.getStatus(), follow.getAcceptedAt(), follow.getCreatedAt());
    }

    private SocialDtos.UserSummary summary(User user, UUID viewerId, Map<UUID, RelationState> relations) {
        return summary(user, viewerId, relations, requiredProfile(user.getId()), requiredSettings(user.getId()));
    }

    private SocialDtos.UserSummary summary(User user, UUID viewerId, Map<UUID, RelationState> relations,
                                           UserProfile profile, UserSettings setting) {
        RelationState relation = relations.get(user.getId());
        Follow.Status followStatus = relation == null ? null : relation.outgoing();
        boolean followsViewer = relation != null && relation.incoming();
        return new SocialDtos.UserSummary(user.getId(), user.getUsername(), profile.getDisplayName(),
                profile.getAvatarMediaId(), setting.isPrivateAccount(), followStatus, followsViewer);
    }

    private Map<UUID, RelationState> relationMap(UUID viewerId, List<User> pageUsers) {
        if (pageUsers.isEmpty()) return Map.of();
        Set<UUID> ids = pageUsers.stream().map(User::getId).collect(Collectors.toSet());
        Map<UUID, RelationState> result = new HashMap<>();
        for (Follow follow : follows.findViewerRelations(viewerId, ids)) {
            boolean outgoing = follow.getFollower().getId().equals(viewerId);
            UUID other = outgoing ? follow.getFollowing().getId() : follow.getFollower().getId();
            RelationState existing = result.getOrDefault(other, new RelationState(null, false));
            result.put(other, outgoing
                    ? new RelationState(follow.getStatus(), existing.incoming())
                    : new RelationState(existing.outgoing(), follow.getStatus() == Follow.Status.ACCEPTED));
        }
        return result;
    }

    private Map<UUID, UserProfile> profileMap(List<User> users) {
        return profiles.findAllById(users.stream().map(User::getId).toList()).stream()
                .collect(Collectors.toMap(UserProfile::getUserId, Function.identity()));
    }

    private Map<UUID, UserSettings> settingMap(List<User> users) {
        return settings.findAllById(users.stream().map(User::getId).toList()).stream()
                .collect(Collectors.toMap(UserSettings::getUserId, Function.identity()));
    }

    private static PageRequest pageRequest(int page, int size, Sort sort) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE)
            throw ApiException.badRequest("INVALID_PAGE", "Page must be non-negative and size must be between 1 and 100");
        return PageRequest.of(page, size, sort);
    }

    private static String requireQuery(String query) {
        if (query == null || query.isBlank() || query.trim().length() > 100)
            throw ApiException.badRequest("INVALID_QUERY", "Search query must contain between 1 and 100 characters");
        return query.trim();
    }

    private static void rejectSelf(UUID actorId, UUID targetId, String message) {
        if (actorId.equals(targetId)) throw ApiException.badRequest("SELF_RELATIONSHIP", message);
    }
}
