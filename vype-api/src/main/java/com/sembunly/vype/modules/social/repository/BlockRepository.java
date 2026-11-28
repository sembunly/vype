package com.sembunly.vype.modules.social.repository;

import com.sembunly.vype.modules.social.entity.Block;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface BlockRepository extends JpaRepository<Block, UUID> {
    Optional<Block> findByBlockerIdAndBlockedId(UUID blockerId, UUID blockedId);
    boolean existsByBlockerIdAndBlockedId(UUID blockerId, UUID blockedId);

    @Query("select count(b) > 0 from Block b where " +
            "(b.blocker.id = :first and b.blocked.id = :second) or " +
            "(b.blocker.id = :second and b.blocked.id = :first)")
    boolean existsBetween(@Param("first") UUID first, @Param("second") UUID second);

    @Query("select b from Block b where b.blocker.id = :userId or b.blocked.id = :userId")
    List<Block> findAllForUser(@Param("userId") UUID userId);

    @EntityGraph(attributePaths = "blocked")
    @Query(value = "select b from Block b where b.blocker.id = :blockerId " +
            "and b.blocked.active = 1 and b.blocked.deletedAt is null " +
            "and b.blocked.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
            "order by b.createdAt desc, b.id desc",
            countQuery = "select count(b.id) from Block b where b.blocker.id = :blockerId " +
                    "and b.blocked.active = 1 and b.blocked.deletedAt is null " +
                    "and b.blocked.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE")
    Page<Block> findVisibleBlocks(@Param("blockerId") UUID blockerId, Pageable pageable);
}
