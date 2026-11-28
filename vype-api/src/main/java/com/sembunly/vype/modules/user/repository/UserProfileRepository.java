package com.sembunly.vype.modules.user.repository;

import com.sembunly.vype.modules.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    @Modifying
    @Query("update UserProfile p set p.followersCount = p.followersCount + 1 where p.userId = :userId")
    int incrementFollowers(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.followingCount = p.followingCount + 1 where p.userId = :userId")
    int incrementFollowing(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.followersCount = p.followersCount - 1 " +
            "where p.userId = :userId and p.followersCount > 0")
    int decrementFollowers(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.followingCount = p.followingCount - 1 " +
            "where p.userId = :userId and p.followingCount > 0")
    int decrementFollowing(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.postsCount = p.postsCount + 1 where p.userId = :userId")
    int incrementPosts(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.postsCount = p.postsCount - 1 where p.userId = :userId and p.postsCount > 0")
    int decrementPosts(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserProfile p set p.avatarMediaId = null " +
            "where p.userId = :userId and p.avatarMediaId = :mediaId")
    int clearAvatar(@Param("userId") UUID userId, @Param("mediaId") UUID mediaId);
}
