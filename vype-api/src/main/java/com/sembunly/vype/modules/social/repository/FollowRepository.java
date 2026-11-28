package com.sembunly.vype.modules.social.repository;

import com.sembunly.vype.modules.social.entity.Follow;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface FollowRepository extends JpaRepository<Follow, UUID> {
    Optional<Follow> findByFollowerIdAndFollowingId(UUID followerId, UUID followingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Follow f where f.follower.id = :followerId and f.following.id = :followingId")
    Optional<Follow> findPairForUpdate(@Param("followerId") UUID followerId,
                                       @Param("followingId") UUID followingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Follow f join fetch f.follower join fetch f.following " +
            "where f.id = :id and f.following.id = :ownerId")
    Optional<Follow> findOwnedRequestForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    @Query("select f from Follow f join fetch f.follower join fetch f.following where " +
            "(f.follower.id = :first and f.following.id = :second) or " +
            "(f.follower.id = :second and f.following.id = :first)")
    List<Follow> findBetween(@Param("first") UUID first, @Param("second") UUID second);

    @Query("select f from Follow f join fetch f.follower join fetch f.following " +
            "where f.follower.id = :userId or f.following.id = :userId")
    List<Follow> findAllForUser(@Param("userId") UUID userId);

    @EntityGraph(attributePaths = "follower")
    @Query(value = "select f from Follow f where f.following.id = :targetId and f.status = :status " +
            "and f.follower.active = 1 and f.follower.deletedAt is null " +
            "and f.follower.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
            "and not exists (select b.id from Block b where " +
            "(b.blocker.id = :viewerId and b.blocked.id = f.follower.id) or " +
            "(b.blocker.id = f.follower.id and b.blocked.id = :viewerId))",
            countQuery = "select count(f.id) from Follow f where f.following.id = :targetId and f.status = :status " +
                    "and f.follower.active = 1 and f.follower.deletedAt is null " +
                    "and f.follower.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
                    "and not exists (select b.id from Block b where " +
                    "(b.blocker.id = :viewerId and b.blocked.id = f.follower.id) or " +
                    "(b.blocker.id = f.follower.id and b.blocked.id = :viewerId))")
    Page<Follow> findVisibleFollowers(@Param("targetId") UUID targetId, @Param("viewerId") UUID viewerId,
                                      @Param("status") Follow.Status status, Pageable pageable);

    @EntityGraph(attributePaths = "following")
    @Query(value = "select f from Follow f where f.follower.id = :targetId and f.status = :status " +
            "and f.following.active = 1 and f.following.deletedAt is null " +
            "and f.following.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
            "and not exists (select b.id from Block b where " +
            "(b.blocker.id = :viewerId and b.blocked.id = f.following.id) or " +
            "(b.blocker.id = f.following.id and b.blocked.id = :viewerId))",
            countQuery = "select count(f.id) from Follow f where f.follower.id = :targetId and f.status = :status " +
                    "and f.following.active = 1 and f.following.deletedAt is null " +
                    "and f.following.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
                    "and not exists (select b.id from Block b where " +
                    "(b.blocker.id = :viewerId and b.blocked.id = f.following.id) or " +
                    "(b.blocker.id = f.following.id and b.blocked.id = :viewerId))")
    Page<Follow> findVisibleFollowing(@Param("targetId") UUID targetId, @Param("viewerId") UUID viewerId,
                                      @Param("status") Follow.Status status, Pageable pageable);

    @EntityGraph(attributePaths = "follower")
    @Query(value = "select f from Follow f where f.following.id = :followingId and f.status = :status " +
            "and f.follower.active = 1 and f.follower.deletedAt is null " +
            "and f.follower.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
            "order by f.createdAt desc, f.id desc",
            countQuery = "select count(f.id) from Follow f where f.following.id = :followingId and f.status = :status " +
                    "and f.follower.active = 1 and f.follower.deletedAt is null " +
                    "and f.follower.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE")
    Page<Follow> findPendingRequests(@Param("followingId") UUID followingId,
                                     @Param("status") Follow.Status status, Pageable pageable);

    boolean existsByFollowerIdAndFollowingIdAndStatus(UUID followerId, UUID followingId, Follow.Status status);

    @Query("select f from Follow f where " +
            "(f.follower.id = :viewerId and f.following.id in :userIds) or " +
            "(f.following.id = :viewerId and f.follower.id in :userIds)")
    List<Follow> findViewerRelations(@Param("viewerId") UUID viewerId,
                                     @Param("userIds") Collection<UUID> userIds);
}
