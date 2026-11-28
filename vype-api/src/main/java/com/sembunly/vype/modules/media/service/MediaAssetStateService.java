package com.sembunly.vype.modules.media.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.modules.media.entity.MediaAsset;
import com.sembunly.vype.modules.media.repository.MediaAssetRepository;
import com.sembunly.vype.modules.user.entity.User;
import com.sembunly.vype.modules.user.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

import java.time.Instant;
import java.util.UUID;

@Service
public class MediaAssetStateService {
    private final MediaAssetRepository assets;
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final R2StorageService storage;

    public MediaAssetStateService(MediaAssetRepository assets, UserRepository users,
                                  UserProfileRepository profiles, R2StorageService storage) {
        this.assets = assets;
        this.users = users;
        this.profiles = profiles;
        this.storage = storage;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MediaAsset createPending(UUID ownerId, MediaValidator.ValidatedMedia media, String objectKey) {
        User owner = users.findById(ownerId).filter(User::isUsable)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        MediaAsset asset = new MediaAsset();
        asset.setOwner(owner);
        asset.setMediaType(media.mediaType());
        asset.setBucketName(storage.bucket());
        asset.setObjectKey(objectKey);
        asset.setMimeType(media.mimeType());
        asset.setFileSize(media.size());
        asset.setWidth(media.width());
        asset.setHeight(media.height());
        asset.setChecksum(media.checksum());
        asset.setStatus(MediaAsset.Status.PENDING);
        return assets.save(asset);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MediaAsset markReady(UUID assetId, UUID ownerId) {
        MediaAsset asset = assets.findOwnedForUpdate(assetId, ownerId)
                .orElseThrow(() -> ApiException.notFound("Media asset not found"));
        if (asset.getActive() != 1 || asset.getDeletedAt() != null)
            throw ApiException.notFound("Media asset not found");
        asset.setStatus(MediaAsset.Status.READY);
        return asset;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(UUID assetId) {
        assets.findById(assetId).ifPresent(asset -> {
            if (asset.getActive() == 1) asset.setStatus(MediaAsset.Status.FAILED);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void softDelete(UUID assetId, UUID ownerId) {
        MediaAsset asset = assets.findOwnedForUpdate(assetId, ownerId)
                .orElseThrow(() -> ApiException.notFound("Media asset not found"));
        if (asset.getActive() != 1 || asset.getDeletedAt() != null)
            throw ApiException.notFound("Media asset not found");
        profiles.clearAvatar(ownerId, assetId);
        asset.setDeletedAt(Instant.now());
        asset.setActive((short) 0);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void softDeleteFailed(UUID assetId) {
        assets.findById(assetId).ifPresent(asset -> {
            if (asset.getActive() == 1 && asset.getStatus() == MediaAsset.Status.FAILED) {
                asset.setDeletedAt(Instant.now());
                asset.setActive((short) 0);
            }
        });
    }
}
