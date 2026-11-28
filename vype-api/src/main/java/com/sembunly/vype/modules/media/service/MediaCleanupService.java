package com.sembunly.vype.modules.media.service;

import com.sembunly.vype.modules.media.entity.MediaAsset;
import com.sembunly.vype.modules.media.repository.MediaAssetRepository;
import org.slf4j.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MediaCleanupService {
    private static final Logger log = LoggerFactory.getLogger(MediaCleanupService.class);
    private static final int BATCH_SIZE = 100;

    private final MediaAssetRepository assets;
    private final R2StorageService storage;
    private final MediaAssetStateService states;

    public MediaCleanupService(MediaAssetRepository assets, R2StorageService storage,
                               MediaAssetStateService states) {
        this.assets = assets;
        this.storage = storage;
        this.states = states;
    }

    @Scheduled(cron = "${app.r2.cleanup-cron:0 30 3 * * *}", zone = "UTC")
    public void cleanFailedUploads() {
        for (MediaAsset asset : failedAssets()) {
            try {
                storage.delete(asset.getObjectKey());
                states.softDeleteFailed(asset.getId());
            } catch (RuntimeException ex) {
                log.warn("Failed to clean media asset {}", asset.getId(), ex);
            }
        }
    }

    private List<MediaAsset> failedAssets() {
        return assets.findCleanupCandidates(MediaAsset.Status.FAILED, PageRequest.of(0, BATCH_SIZE)).getContent();
    }
}
