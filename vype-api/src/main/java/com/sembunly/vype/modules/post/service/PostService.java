package com.sembunly.vype.modules.post.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.media.entity.MediaAsset;
import com.sembunly.vype.modules.media.repository.MediaAssetRepository;
import com.sembunly.vype.modules.media.service.R2StorageService;
import com.sembunly.vype.modules.post.dto.PostDtos;
import com.sembunly.vype.modules.post.entity.*;
import com.sembunly.vype.modules.post.repository.*;
import com.sembunly.vype.modules.social.entity.Follow;
import com.sembunly.vype.modules.social.repository.*;
import com.sembunly.vype.modules.user.entity.*;
import com.sembunly.vype.modules.user.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class PostService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern CAPTION_HASHTAG = Pattern.compile("(?<![\\p{L}\\p{N}_])#([\\p{L}\\p{N}_]{1,100})");

    private final PostRepository posts;
    private final PostMediaRepository postMedia;
    private final MediaAssetRepository assets;
    private final HashtagRepository hashtags;
    private final PostHashtagRepository postHashtags;
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final UserSettingsRepository settings;
    private final FollowRepository follows;
    private final BlockRepository blocks;
    private final R2StorageService storage;

    public PostService(PostRepository posts, PostMediaRepository postMedia, MediaAssetRepository assets,
                       HashtagRepository hashtags, PostHashtagRepository postHashtags, UserRepository users,
                       UserProfileRepository profiles, UserSettingsRepository settings, FollowRepository follows,
                       BlockRepository blocks, R2StorageService storage) {
        this.posts = posts; this.postMedia = postMedia; this.assets = assets; this.hashtags = hashtags;
        this.postHashtags = postHashtags; this.users = users; this.profiles = profiles; this.settings = settings;
        this.follows = follows; this.blocks = blocks; this.storage = storage;
    }

    @Transactional
    public PostDtos.PostResponse create(UUID ownerId, PostDtos.CreatePostRequest request) {
        User owner = requiredActiveUser(ownerId);
        validateCoordinates(request.latitude(), request.longitude(), true);
        Post post = new Post();
        post.setUser(owner);
        post.setPostType(Post.Type.POST);
        post.setCaption(trimToNull(request.caption()));
        post.setLocationName(trimToNull(request.locationName()));
        post.setLatitude(request.latitude()); post.setLongitude(request.longitude());
        post.setVisibility(request.visibility() == null ? Post.Visibility.PUBLIC : request.visibility());
        if (request.allowComments() != null) post.setAllowComments(request.allowComments());
        if (request.hideLikeCount() != null) post.setHideLikeCount(request.hideLikeCount());
        post.setStatus(Post.Status.PUBLISHED); post.setPublishedAt(Instant.now());
        posts.save(post);
        replaceMedia(post, ownerId, request.media());
        replaceHashtags(post.getId(), normalizedHashtags(post.getCaption(), request.hashtags()));
        requireUpdated(profiles.incrementPosts(ownerId));
        return toResponse(post);
    }

    @Transactional(readOnly = true)
    public PostDtos.PostResponse get(UUID viewerId, UUID postId) {
        Post post = posts.findActivePublished(postId, Post.Status.PUBLISHED)
                .orElseThrow(() -> ApiException.notFound("Post not found"));
        requireViewAccess(viewerId, post);
        return toResponse(post);
    }

    @Transactional
    public PostDtos.PostResponse update(UUID ownerId, UUID postId, PostDtos.UpdatePostRequest request) {
        Post post = posts.findOwnedActiveForUpdate(postId, ownerId)
                .filter(Post::isActivePublished).orElseThrow(() -> ApiException.notFound("Post not found"));
        if (Boolean.TRUE.equals(request.clearCaption())) post.setCaption(null);
        else if (request.caption() != null) post.setCaption(trimToNull(request.caption()));
        if (Boolean.TRUE.equals(request.clearLocation())) post.setLocationName(null);
        else if (request.locationName() != null) post.setLocationName(trimToNull(request.locationName()));
        if (Boolean.TRUE.equals(request.clearLocationCoordinates())) {
            post.setLatitude(null); post.setLongitude(null);
        } else if (request.latitude() != null || request.longitude() != null) {
            validateCoordinates(request.latitude(), request.longitude(), false);
            post.setLatitude(request.latitude()); post.setLongitude(request.longitude());
        }
        if (request.visibility() != null) post.setVisibility(request.visibility());
        if (request.allowComments() != null) post.setAllowComments(request.allowComments());
        if (request.hideLikeCount() != null) post.setHideLikeCount(request.hideLikeCount());
        if (request.media() != null) replaceMedia(post, ownerId, request.media());
        if (request.hashtags() != null || request.caption() != null || Boolean.TRUE.equals(request.clearCaption()))
            replaceHashtags(post.getId(), normalizedHashtags(post.getCaption(), request.hashtags()));
        return toResponse(post);
    }

    @Transactional
    public void delete(UUID ownerId, UUID postId) {
        Post post = posts.findOwnedActiveForUpdate(postId, ownerId)
                .filter(Post::isActivePublished).orElseThrow(() -> ApiException.notFound("Post not found"));
        for (UUID hashtagId : postHashtags.findHashtagIdsByPostId(postId)) hashtags.adjustPostsCount(hashtagId, -1);
        post.setActive((short) 0); post.setDeletedAt(Instant.now()); post.setStatus(Post.Status.REMOVED);
        requireUpdated(profiles.decrementPosts(ownerId));
    }

    @Transactional(readOnly = true)
    public PageResponse<PostDtos.PostResponse> listByUser(UUID viewerId, UUID targetId, int page, int size) {
        PageRequest request = pageRequest(page, size);
        User target = requiredActiveUser(targetId);
        if (blocks.existsBetween(viewerId, targetId)) throw ApiException.notFound("User not found");
        boolean owner = viewerId.equals(targetId);
        boolean follower = follows.existsByFollowerIdAndFollowingIdAndStatus(viewerId, targetId, Follow.Status.ACCEPTED);
        if (!owner && requiredSettings(targetId).isPrivateAccount() && !follower)
            throw ApiException.forbidden("This account is private");
        return PageResponse.from(posts.findVisibleByUserId(target.getId(), Post.Status.PUBLISHED, owner, follower,
                Post.Visibility.PUBLIC, Post.Visibility.FOLLOWERS,
                PageRequest.of(request.getPageNumber(), request.getPageSize(), Sort.by(Sort.Direction.DESC, "publishedAt").and(Sort.by(Sort.Direction.DESC, "id")))), this::toResponse);
    }

    private void requireViewAccess(UUID viewerId, Post post) {
        UUID ownerId = post.getUser().getId();
        if (blocks.existsBetween(viewerId, ownerId)) throw ApiException.notFound("Post not found");
        boolean owner = viewerId.equals(ownerId);
        boolean follower = follows.existsByFollowerIdAndFollowingIdAndStatus(viewerId, ownerId, Follow.Status.ACCEPTED);
        if (!owner && requiredSettings(ownerId).isPrivateAccount() && !follower)
            throw ApiException.notFound("Post not found");
        if (!owner && post.getVisibility() != Post.Visibility.PUBLIC
                && !(post.getVisibility() == Post.Visibility.FOLLOWERS && follower))
            throw ApiException.notFound("Post not found");
    }

    private void replaceMedia(Post post, UUID ownerId, List<PostDtos.MediaRequest> requested) {
        Set<UUID> ids = new HashSet<>();
        for (PostDtos.MediaRequest item : requested) {
            if (!ids.add(item.mediaId())) throw ApiException.badRequest("DUPLICATE_MEDIA", "Each media asset may be used only once");
        }
        List<MediaAsset> media = new ArrayList<>();
        for (PostDtos.MediaRequest item : requested) {
            MediaAsset asset = assets.findByIdAndOwnerIdAndActive(item.mediaId(), ownerId, (short) 1)
                    .filter(MediaAsset::isReady)
                    .orElseThrow(() -> ApiException.badRequest("INVALID_MEDIA", "Media must be an owned, ready image or video"));
            if (asset.getMediaType() == MediaAsset.MediaType.AUDIO)
                throw ApiException.badRequest("INVALID_MEDIA", "Posts support only image and video media");
            media.add(asset);
        }
        postMedia.deleteByPostId(post.getId());
        for (int i = 0; i < requested.size(); i++) {
            PostMedia link = new PostMedia(); link.setPost(post); link.setMedia(media.get(i)); link.setSortOrder((short) i);
            link.setAltText(trimToNull(requested.get(i).altText())); postMedia.save(link);
        }
    }

    private void replaceHashtags(UUID postId, Set<String> names) {
        List<UUID> previous = postHashtags.findHashtagIdsByPostId(postId);
        postHashtags.deleteByPostId(postId);
        previous.forEach(id -> hashtags.adjustPostsCount(id, -1));
        if (names.isEmpty()) return;
        Map<String, Hashtag> found = hashtags.findByNormalizedNames(names).stream()
                .collect(Collectors.toMap(h -> h.getName().toLowerCase(Locale.ROOT), h -> h));
        for (String name : names) {
            Hashtag hashtag = found.get(name);
            if (hashtag == null) { hashtag = new Hashtag(); hashtag.setName(name); hashtag = hashtags.save(hashtag); }
            PostHashtag link = new PostHashtag(); link.setPostId(postId); link.setHashtagId(hashtag.getId()); postHashtags.save(link);
            hashtags.adjustPostsCount(hashtag.getId(), 1);
        }
    }

    private PostDtos.PostResponse toResponse(Post post) {
        List<PostDtos.MediaResponse> media = postMedia.findByPostIdOrdered(post.getId()).stream().map(link -> {
            MediaAsset asset = link.getMedia();
            try {
                URI url = storage.presignedGet(asset.getObjectKey(), asset.getMimeType());
                return new PostDtos.MediaResponse(asset.getId(), asset.getMediaType(), asset.getMimeType(), asset.getWidth(),
                        asset.getHeight(), asset.getDurationMs(), link.getAltText(), link.getSortOrder(), url.toString());
            } catch (R2StorageService.StorageException ex) {
                throw ApiException.badGateway("MEDIA_STORAGE_ERROR", "Media storage is temporarily unavailable");
            }
        }).toList();
        Long likes = post.isHideLikeCount() ? null : post.getLikesCount();
        return new PostDtos.PostResponse(post.getId(), new PostDtos.AuthorResponse(post.getUser().getId(), post.getUser().getUsername()),
                post.getCaption(), post.getLocationName(), post.getLatitude(), post.getLongitude(), post.getVisibility(),
                post.isAllowComments(), post.isHideLikeCount(), likes, post.getCommentsCount(), post.getSharesCount(),
                postHashtags.findNamesByPostId(post.getId()), media, post.getPublishedAt(), post.getCreatedAt(), post.getUpdatedAt());
    }

    private Set<String> normalizedHashtags(String caption, List<String> explicit) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        if (caption != null) { Matcher matcher = CAPTION_HASHTAG.matcher(caption); while (matcher.find()) result.add(matcher.group(1).toLowerCase(Locale.ROOT)); }
        if (explicit != null) for (String raw : explicit) {
            String name = raw == null ? "" : raw.trim();
            if (name.startsWith("#")) name = name.substring(1);
            if (!name.matches("[\\p{L}\\p{N}_]{1,100}")) throw ApiException.badRequest("INVALID_HASHTAG", "Hashtags may contain letters, numbers, and underscores only");
            result.add(name.toLowerCase(Locale.ROOT));
        }
        if (result.size() > 30) throw ApiException.badRequest("TOO_MANY_HASHTAGS", "A post may contain at most 30 hashtags");
        return result;
    }

    private User requiredActiveUser(UUID id) { return users.findById(id).filter(User::isUsable).orElseThrow(() -> ApiException.notFound("User not found")); }
    private UserSettings requiredSettings(UUID id) { return settings.findById(id).orElseThrow(() -> new IllegalStateException("User settings are missing")); }
    private static void requireUpdated(int count) { if (count != 1) throw new IllegalStateException("User profile is missing"); }
    private static String trimToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private static void validateCoordinates(java.math.BigDecimal latitude, java.math.BigDecimal longitude, boolean allowBothNull) {
        if ((latitude == null) != (longitude == null) || (!allowBothNull && latitude == null))
            throw ApiException.badRequest("INVALID_LOCATION", "Latitude and longitude must be supplied together");
    }
    private static PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) throw ApiException.badRequest("INVALID_PAGE", "Page must be non-negative and size must be between 1 and 100");
        return PageRequest.of(page, size);
    }
}
