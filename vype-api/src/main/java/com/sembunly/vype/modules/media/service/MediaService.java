package com.sembunly.vype.modules.media.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.media.config.R2Properties;
import com.sembunly.vype.modules.media.dto.MediaDtos;
import com.sembunly.vype.modules.media.entity.MediaAsset;
import com.sembunly.vype.modules.media.repository.MediaAssetRepository;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MediaService {
    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final MediaValidator validator;
    private final R2StorageService storage;
    private final MediaAssetStateService states;
    private final MediaAssetRepository assets;
    private final R2Properties properties;

    public MediaService(MediaValidator validator, R2StorageService storage, MediaAssetStateService states,
                        MediaAssetRepository assets, R2Properties properties) {
        this.validator = validator;
        this.storage = storage;
        this.states = states;
        this.assets = assets;
        this.properties = properties;
    }

    public MediaDtos.MediaResponse upload(UUID ownerId, MultipartFile file) {
        MediaValidator.ValidatedMedia media = validator.validate(file);
        String objectKey = objectKey(ownerId, media.extension());
        MediaAsset asset = states.createPending(ownerId, media, objectKey);
        boolean uploaded = false;
        try {
            storage.upload(objectKey, file, media.mimeType(), media.checksum(), ownerId);
            uploaded = true;
            return toResponse(states.markReady(asset.getId(), ownerId));
        } catch (RuntimeException ex) {
            if (uploaded) deleteQuietly(objectKey);
            markFailedQuietly(asset.getId());
            if (ex instanceof ApiException apiException) throw apiException;
            throw ApiException.badGateway("MEDIA_STORAGE_ERROR", "Media storage is temporarily unavailable");
        }
    }

    @Transactional(readOnly = true)
    public MediaDtos.MediaResponse get(UUID ownerId, UUID mediaId) {
        return toResponse(requiredOwnedActive(ownerId, mediaId));
    }

    @Transactional(readOnly = true)
    public PageResponse<MediaDtos.MediaResponse> list(UUID ownerId, int page, int size) {
        PageRequest request = pageRequest(page, size);
        Page<MediaAsset> result = assets.findByOwnerIdAndActive(ownerId, (short) 1, request);
        return PageResponse.from(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public MediaDtos.PresignedUrlResponse presignedUrl(UUID ownerId, UUID mediaId) {
        MediaAsset asset = requiredReady(ownerId, mediaId);
        URI url;
        try {
            url = storage.presignedGet(asset.getObjectKey(), asset.getMimeType());
        } catch (R2StorageService.StorageException ex) {
            throw ApiException.badGateway("MEDIA_STORAGE_ERROR", "Media storage is temporarily unavailable");
        }
        return new MediaDtos.PresignedUrlResponse(url.toString(), Instant.now().plus(properties.presignTtl()));
    }

    @Transactional(readOnly = true)
    public URI contentUrl(UUID ownerId, UUID mediaId) {
        MediaAsset asset = requiredReady(ownerId, mediaId);
        try {
            return storage.presignedGet(asset.getObjectKey(), asset.getMimeType());
        } catch (R2StorageService.StorageException ex) {
            throw ApiException.badGateway("MEDIA_STORAGE_ERROR", "Media storage is temporarily unavailable");
        }
    }

    public void delete(UUID ownerId, UUID mediaId) {
        MediaAsset asset = requiredOwnedActive(ownerId, mediaId);
        try {
            storage.delete(asset.getObjectKey());
        } catch (R2StorageService.StorageException ex) {
            throw ApiException.badGateway("MEDIA_STORAGE_ERROR", "Media storage is temporarily unavailable");
        }
        states.softDelete(mediaId, ownerId);
    }

    private MediaAsset requiredOwnedActive(UUID ownerId, UUID mediaId) {
        return assets.findByIdAndOwnerIdAndActive(mediaId, ownerId, (short) 1)
                .orElseThrow(() -> ApiException.notFound("Media asset not found"));
    }

    private MediaAsset requiredReady(UUID ownerId, UUID mediaId) {
        MediaAsset asset = requiredOwnedActive(ownerId, mediaId);
        if (!asset.isReady()) throw ApiException.conflict("MEDIA_NOT_READY", "Media asset is not ready");
        return asset;
    }

    private MediaDtos.MediaResponse toResponse(MediaAsset asset) {
        return new MediaDtos.MediaResponse(asset.getId(), asset.getMediaType(), asset.getMimeType(),
                asset.getFileSize(), asset.getWidth(), asset.getHeight(), asset.getDurationMs(),
                asset.getChecksum(), asset.getStatus(), asset.getCreatedAt(), asset.getUpdatedAt());
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE)
            throw ApiException.badRequest("INVALID_PAGE", "Page must be non-negative and size must be between 1 and 100");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")
                .and(Sort.by(Sort.Direction.DESC, "id")));
    }

    private String objectKey(UUID ownerId, String extension) {
        String month = DateTimeFormatter.ofPattern("uuuu/MM").withZone(ZoneOffset.UTC).format(Instant.now());
        return "users/" + ownerId + "/" + month + "/" + UUID.randomUUID() + "." + extension;
    }

    private void deleteQuietly(String objectKey) {
        try {
            storage.delete(objectKey);
        } catch (RuntimeException cleanupFailure) {
            log.warn("Unable to remove R2 object after media transaction failure: {}", objectKey, cleanupFailure);
        }
    }

    private void markFailedQuietly(UUID assetId) {
        try {
            states.markFailed(assetId);
        } catch (RuntimeException stateFailure) {
            log.error("Unable to mark media asset {} as failed", assetId, stateFailure);
        }
    }
}
