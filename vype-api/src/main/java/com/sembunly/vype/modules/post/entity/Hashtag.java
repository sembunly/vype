package com.sembunly.vype.modules.post.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "hashtags")
@Getter
@Setter
public class Hashtag {
    @Id @Generated @ColumnDefault("uuidv7()") private UUID id;
    @Column(nullable = false, length = 100) private String name;
    @Column(name = "posts_count", nullable = false) private long postsCount;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }
}
