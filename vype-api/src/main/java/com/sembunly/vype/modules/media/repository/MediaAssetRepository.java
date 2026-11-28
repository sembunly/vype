package com.sembunly.vype.modules.media.repository;

import com.sembunly.vype.modules.media.entity.MediaAsset;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    Optional<MediaAsset> findByIdAndOwnerIdAndActive(UUID id, UUID ownerId, short active);

    Page<MediaAsset> findByOwnerIdAndActive(UUID ownerId, short active, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MediaAsset m join fetch m.owner where m.id = :id and m.owner.id = :ownerId")
    Optional<MediaAsset> findOwnedForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    @Query("select m from MediaAsset m where m.status = :status and m.active = 1 order by m.createdAt asc")
    Page<MediaAsset> findCleanupCandidates(@Param("status") MediaAsset.Status status, Pageable pageable);
}
