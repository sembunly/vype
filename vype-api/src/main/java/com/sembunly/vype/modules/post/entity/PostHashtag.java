package com.sembunly.vype.modules.post.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "post_hashtags")
@IdClass(PostHashtag.Key.class)
@Getter
@Setter
public class PostHashtag {
    @Id @Column(name = "post_id") private UUID postId;
    @Id @Column(name = "hashtag_id") private UUID hashtagId;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }

    public static class Key implements Serializable {
        private UUID postId;
        private UUID hashtagId;
        public Key() { }
        public Key(UUID postId, UUID hashtagId) { this.postId = postId; this.hashtagId = hashtagId; }
        @Override public boolean equals(Object other) {
            return other instanceof Key key && java.util.Objects.equals(postId, key.postId)
                    && java.util.Objects.equals(hashtagId, key.hashtagId);
        }
        @Override public int hashCode() { return java.util.Objects.hash(postId, hashtagId); }
    }
}
