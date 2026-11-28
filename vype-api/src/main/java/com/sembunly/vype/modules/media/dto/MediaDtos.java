package com.sembunly.vype.modules.media.dto;

import com.sembunly.vype.modules.media.entity.MediaAsset;

import java.time.Instant;
import java.util.UUID;

public final class MediaDtos {
    private MediaDtos() { }

    public record MediaResponse(
            UUID id,
            MediaAsset.MediaType mediaType,
            String mimeType,
            long fileSize,
            Integer width,
            Integer height,
            Long durationMs,
            String checksum,
            MediaAsset.Status status,
            Instant createdAt,
            Instant updatedAt) { }

    public record PresignedUrlResponse(String url, Instant expiresAt) { }
}
