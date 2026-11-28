package com.sembunly.vype.modules.post.dto;

import com.sembunly.vype.modules.media.entity.MediaAsset;
import com.sembunly.vype.modules.post.entity.Post;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class PostDtos {
    private PostDtos() { }

    public record MediaRequest(@NotNull UUID mediaId, @Size(max = 500) String altText) { }

    public record CreatePostRequest(
            @Size(max = 2200) String caption,
            @Size(max = 255) String locationName,
            @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
            Post.Visibility visibility,
            Boolean allowComments,
            Boolean hideLikeCount,
            @NotEmpty @Size(max = 20) List<@Valid MediaRequest> media,
            @Size(max = 30) List<@Size(min = 1, max = 100) String> hashtags) { }

    public record UpdatePostRequest(
            @Size(max = 2200) String caption, Boolean clearCaption,
            @Size(max = 255) String locationName, Boolean clearLocation,
            @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
            Boolean clearLocationCoordinates,
            Post.Visibility visibility, Boolean allowComments, Boolean hideLikeCount,
            @Size(min = 1, max = 20) List<@Valid MediaRequest> media,
            @Size(max = 30) List<@Size(min = 1, max = 100) String> hashtags) { }

    public record MediaResponse(UUID id, MediaAsset.MediaType mediaType, String mimeType,
                                Integer width, Integer height, Long durationMs, String altText,
                                short sortOrder, String url) { }

    public record AuthorResponse(UUID id, String username) { }

    public record PostResponse(UUID id, AuthorResponse author, String caption, String locationName,
                               BigDecimal latitude, BigDecimal longitude, Post.Visibility visibility,
                               boolean allowComments, boolean hideLikeCount, Long likesCount,
                               long commentsCount, long sharesCount, List<String> hashtags,
                               List<MediaResponse> media, Instant publishedAt, Instant createdAt,
                               Instant updatedAt) { }
}
