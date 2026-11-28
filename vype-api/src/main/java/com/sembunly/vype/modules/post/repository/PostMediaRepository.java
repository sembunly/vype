package com.sembunly.vype.modules.post.repository;

import com.sembunly.vype.modules.post.entity.PostMedia;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface PostMediaRepository extends JpaRepository<PostMedia, UUID> {
    @Query("select pm from PostMedia pm join fetch pm.media where pm.post.id = :postId order by pm.sortOrder asc")
    List<PostMedia> findByPostIdOrdered(@Param("postId") UUID postId);
    @Modifying @Query("delete from PostMedia pm where pm.post.id = :postId")
    void deleteByPostId(@Param("postId") UUID postId);
}
