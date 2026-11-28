package com.sembunly.vype.modules.post.repository;

import com.sembunly.vype.modules.post.entity.PostHashtag;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface PostHashtagRepository extends JpaRepository<PostHashtag, PostHashtag.Key> {
    @Query("select h.name from PostHashtag ph, Hashtag h where ph.postId = :postId and ph.hashtagId = h.id order by h.name")
    List<String> findNamesByPostId(@Param("postId") UUID postId);
    @Query("select ph.hashtagId from PostHashtag ph where ph.postId = :postId")
    List<UUID> findHashtagIdsByPostId(@Param("postId") UUID postId);
    @Modifying @Query("delete from PostHashtag ph where ph.postId = :postId")
    void deleteByPostId(@Param("postId") UUID postId);
}
