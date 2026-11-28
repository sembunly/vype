package com.sembunly.vype.modules.post.entity;

import com.sembunly.vype.modules.media.entity.MediaAsset;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "post_media")
@Getter
@Setter
public class PostMedia {
    @Id @Generated @ColumnDefault("uuidv7()") private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "post_id", nullable = false) private Post post;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "media_id", nullable = false) private MediaAsset media;
    @Column(name = "sort_order", nullable = false) private short sortOrder;
    @Column(name = "alt_text", length = 500) private String altText;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }
}
