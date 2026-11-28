package com.sembunly.vype.modules.post.entity;

import com.sembunly.vype.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "posts")
@Getter
@Setter
public class Post {
    public enum Type { POST, REEL }
    public enum Visibility { PUBLIC, FOLLOWERS, ONLY_ME }
    public enum Status { DRAFT, PUBLISHED, ARCHIVED, REMOVED }

    @Id @Generated @ColumnDefault("uuidv7()")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING) @Column(name = "post_type", nullable = false, length = 30)
    private Type postType = Type.POST;
    @Column(length = 2200) private String caption;
    @Column(name = "location_name", length = 255) private String locationName;
    @Column(precision = 9, scale = 6) private BigDecimal latitude;
    @Column(precision = 9, scale = 6) private BigDecimal longitude;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Visibility visibility = Visibility.PUBLIC;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Status status = Status.DRAFT;
    @Column(name = "allow_comments", nullable = false) private boolean allowComments = true;
    @Column(name = "hide_like_count", nullable = false) private boolean hideLikeCount;
    @Column(name = "likes_count", nullable = false) private long likesCount;
    @Column(name = "comments_count", nullable = false) private long commentsCount;
    @Column(name = "shares_count", nullable = false) private long sharesCount;
    @Column(name = "published_at") private Instant publishedAt;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "deleted_at") private Instant deletedAt;
    @Column(name = "is_active", nullable = false) private short active = 1;

    @PrePersist void create() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void update() { updatedAt = Instant.now(); }
    public boolean isActivePublished() { return active == 1 && deletedAt == null && status == Status.PUBLISHED; }
}
