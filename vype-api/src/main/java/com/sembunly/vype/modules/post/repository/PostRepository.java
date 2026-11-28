package com.sembunly.vype.modules.post.repository;

import com.sembunly.vype.modules.post.entity.Post;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface PostRepository extends JpaRepository<Post, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Post p join fetch p.user where p.id = :id and p.user.id = :ownerId and p.active = 1")
    Optional<Post> findOwnedActiveForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    @Query("select p from Post p join fetch p.user where p.id = :id and p.active = 1 and p.status = :status")
    Optional<Post> findActivePublished(@Param("id") UUID id, @Param("status") Post.Status status);

    @Query(value = "select p from Post p join fetch p.user where p.user.id = :userId and p.active = 1 " +
            "and p.status = :status and (:owner = true or p.visibility = :publicVisibility or " +
            "(:follower = true and p.visibility = :followersVisibility))",
            countQuery = "select count(p) from Post p where p.user.id = :userId and p.active = 1 " +
                    "and p.status = :status and (:owner = true or p.visibility = :publicVisibility or " +
                    "(:follower = true and p.visibility = :followersVisibility))")
    Page<Post> findVisibleByUserId(@Param("userId") UUID userId, @Param("status") Post.Status status,
                                   @Param("owner") boolean owner, @Param("follower") boolean follower,
                                   @Param("publicVisibility") Post.Visibility publicVisibility,
                                   @Param("followersVisibility") Post.Visibility followersVisibility, Pageable pageable);
}
