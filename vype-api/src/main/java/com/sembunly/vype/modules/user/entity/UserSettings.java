package com.sembunly.vype.modules.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_settings")
@Getter
@Setter
public class UserSettings {
    public enum Audience { EVERYONE, FOLLOWERS, NONE }
    public enum Theme { LIGHT, DARK, SYSTEM }

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "is_private", nullable = false)
    private boolean privateAccount;

    @Column(name = "show_online_status", nullable = false)
    private boolean showOnlineStatus = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "allow_messages", nullable = false, length = 30)
    private Audience allowMessages = Audience.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "allow_story_replies", nullable = false, length = 30)
    private Audience allowStoryReplies = Audience.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "allow_comments", nullable = false, length = 30)
    private Audience allowComments = Audience.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Theme theme = Theme.SYSTEM;

    @Column(nullable = false, length = 10)
    private String language = "en";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void touch() { updatedAt = Instant.now(); }
}
