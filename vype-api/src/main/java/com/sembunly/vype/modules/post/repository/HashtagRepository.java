package com.sembunly.vype.modules.post.repository;

import com.sembunly.vype.modules.post.entity.Hashtag;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface HashtagRepository extends JpaRepository<Hashtag, UUID> {
    @Query("select h from Hashtag h where lower(h.name) in :names")
    List<Hashtag> findByNormalizedNames(@Param("names") Collection<String> names);
    @Modifying @Query("update Hashtag h set h.postsCount = h.postsCount + :amount where h.id = :id and h.postsCount + :amount >= 0")
    int adjustPostsCount(@Param("id") UUID id, @Param("amount") long amount);
}
