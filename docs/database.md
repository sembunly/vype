# VYPE database

PostgreSQL 18; UUIDv7; UTC; 38 tables. Run schema.sql, indexes.sql, then optional development seed.sql in that order against an empty database. Each script is transactional and intended to run once.

## Table definitions

### users
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), username varchar(30) NOT NULL CHECK (username ~ '^[a-zA-Z0-9._]{3,30}$'), email varchar(254) NOT NULL, password_hash varchar(255) NOT NULL, role varchar(30) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','MODERATOR','ADMIN')), status varchar(30) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('ACTIVE','SUSPENDED','DEACTIVATED','PENDING')), email_verified_at timestamptz, last_login_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL))
```

### user_devices
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, installation_id varchar(255) NOT NULL, device_name varchar(100), platform varchar(30) NOT NULL CHECK (platform IN ('IOS','ANDROID')), fcm_token text UNIQUE, app_version varchar(30), last_active_at timestamptz, revoked_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(user_id,installation_id), UNIQUE(id,user_id)
```

### refresh_tokens
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, device_id uuid, token_hash varchar(128) NOT NULL UNIQUE, token_family_id uuid NOT NULL, replaced_by_id uuid, expires_at timestamptz NOT NULL, revoked_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(id,user_id), FOREIGN KEY(device_id,user_id) REFERENCES user_devices(id,user_id) ON DELETE CASCADE, FOREIGN KEY(replaced_by_id,user_id) REFERENCES refresh_tokens(id,user_id), CHECK(expires_at>created_at), CHECK(replaced_by_id IS DISTINCT FROM id)
```

### password_reset_tokens
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, token_hash varchar(128) NOT NULL UNIQUE, expires_at timestamptz NOT NULL, used_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), CHECK(expires_at>created_at)
```

### email_verification_tokens
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, email varchar(254) NOT NULL, token_hash varchar(128) NOT NULL UNIQUE, expires_at timestamptz NOT NULL, verified_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), CHECK(expires_at>created_at)
```

### media_assets
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), owner_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, media_type varchar(30) NOT NULL CHECK (media_type IN ('IMAGE','VIDEO','AUDIO')), storage_provider varchar(30) NOT NULL CHECK (storage_provider IN ('R2','S3')), bucket_name varchar(100) NOT NULL, object_key varchar(1024) NOT NULL, thumbnail_key varchar(1024), mime_type varchar(100) NOT NULL, file_size bigint NOT NULL CHECK (file_size>0), width integer CHECK (width>0), height integer CHECK (height>0), duration_ms bigint CHECK (duration_ms>0), checksum varchar(128), status varchar(30) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','PROCESSING','READY','FAILED')), created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), UNIQUE(storage_provider,bucket_name,object_key)
```

### user_profiles
```sql
user_id uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE, display_name varchar(100) NOT NULL, bio varchar(150), website varchar(500), avatar_media_id uuid REFERENCES media_assets(id) ON DELETE SET NULL, gender varchar(30), date_of_birth date, followers_count bigint NOT NULL DEFAULT 0 CHECK (followers_count>=0), following_count bigint NOT NULL DEFAULT 0 CHECK (following_count>=0), posts_count bigint NOT NULL DEFAULT 0 CHECK (posts_count>=0), created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now()
```

### user_settings
```sql
user_id uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE, is_private boolean NOT NULL DEFAULT false, show_online_status boolean NOT NULL DEFAULT true, allow_messages varchar(30) NOT NULL DEFAULT 'EVERYONE' CHECK (allow_messages IN ('EVERYONE','FOLLOWERS','NONE')), allow_story_replies varchar(30) NOT NULL DEFAULT 'EVERYONE' CHECK (allow_story_replies IN ('EVERYONE','FOLLOWERS','NONE')), allow_comments varchar(30) NOT NULL DEFAULT 'EVERYONE' CHECK (allow_comments IN ('EVERYONE','FOLLOWERS','NONE')), theme varchar(30) NOT NULL DEFAULT 'SYSTEM' CHECK (theme IN ('LIGHT','DARK','SYSTEM')), language varchar(10) NOT NULL DEFAULT 'en', updated_at timestamptz NOT NULL DEFAULT now()
```

### follows
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), follower_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, following_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, status varchar(30) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','ACCEPTED')), accepted_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(follower_id,following_id), CHECK(follower_id<>following_id), CHECK((status='ACCEPTED')=(accepted_at IS NOT NULL))
```

### blocks
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), blocker_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, blocked_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(blocker_id,blocked_id), CHECK(blocker_id<>blocked_id)
```

### posts
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, post_type varchar(30) NOT NULL CHECK (post_type IN ('POST','REEL')), caption varchar(2200), location_name varchar(255), latitude numeric(9,6) CHECK(latitude BETWEEN -90 AND 90), longitude numeric(9,6) CHECK(longitude BETWEEN -180 AND 180), visibility varchar(30) NOT NULL DEFAULT 'PUBLIC' CHECK (visibility IN ('PUBLIC','FOLLOWERS','ONLY_ME')), status varchar(30) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED','REMOVED')), allow_comments boolean NOT NULL DEFAULT true, hide_like_count boolean NOT NULL DEFAULT false, likes_count bigint NOT NULL DEFAULT 0 CHECK (likes_count>=0), comments_count bigint NOT NULL DEFAULT 0 CHECK (comments_count>=0), shares_count bigint NOT NULL DEFAULT 0 CHECK (shares_count>=0), published_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), CHECK((latitude IS NULL)=(longitude IS NULL)), CHECK(status<>'PUBLISHED' OR published_at IS NOT NULL)
```

### post_media
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, media_id uuid NOT NULL REFERENCES media_assets(id) ON DELETE RESTRICT, sort_order smallint NOT NULL CHECK(sort_order BETWEEN 0 AND 19), alt_text varchar(500), created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(post_id,sort_order), UNIQUE(post_id,media_id)
```

### post_likes
```sql
post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (post_id,user_id)
```

### comments
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, parent_id uuid, content varchar(2000) NOT NULL CHECK(length(trim(content))>0), likes_count bigint NOT NULL DEFAULT 0 CHECK (likes_count>=0), created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), UNIQUE(id,post_id), FOREIGN KEY(parent_id,post_id) REFERENCES comments(id,post_id) ON DELETE CASCADE, CHECK(parent_id IS DISTINCT FROM id)
```

### comment_likes
```sql
comment_id uuid NOT NULL REFERENCES comments(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (comment_id,user_id)
```

### bookmarks
```sql
user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (user_id,post_id)
```

### post_shares
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, share_type varchar(30) NOT NULL CHECK (share_type IN ('DIRECT_MESSAGE','COPY_LINK','EXTERNAL')), created_at timestamptz NOT NULL DEFAULT now()
```

### hashtags
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), name varchar(100) NOT NULL CHECK(length(trim(name))>0), posts_count bigint NOT NULL DEFAULT 0 CHECK (posts_count>=0), created_at timestamptz NOT NULL DEFAULT now()
```

### post_hashtags
```sql
post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, hashtag_id uuid NOT NULL REFERENCES hashtags(id) ON DELETE CASCADE, created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (post_id,hashtag_id)
```

### music_artists
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), name varchar(255) NOT NULL, avatar_media_id uuid REFERENCES media_assets(id) ON DELETE SET NULL, external_provider varchar(50), external_id varchar(255), created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), UNIQUE(external_provider,external_id), CHECK((external_provider IS NULL)=(external_id IS NULL))
```

### music_tracks
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), artist_id uuid NOT NULL REFERENCES music_artists(id) ON DELETE RESTRICT, title varchar(255) NOT NULL, album_name varchar(255), audio_media_id uuid REFERENCES media_assets(id) ON DELETE RESTRICT, cover_media_id uuid REFERENCES media_assets(id) ON DELETE SET NULL, duration_ms integer NOT NULL CHECK (duration_ms>0), external_provider varchar(50), external_id varchar(255), is_explicit boolean NOT NULL DEFAULT false, created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), UNIQUE(external_provider,external_id), CHECK((external_provider IS NULL)=(external_id IS NULL))
```

### music_licenses
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), track_id uuid NOT NULL REFERENCES music_tracks(id) ON DELETE RESTRICT, license_type varchar(50) NOT NULL, rights_holder varchar(255) NOT NULL, territory_code varchar(10) NOT NULL, allow_posts boolean NOT NULL DEFAULT false, allow_stories boolean NOT NULL DEFAULT false, allow_reels boolean NOT NULL DEFAULT false, max_clip_duration_ms integer CHECK (max_clip_duration_ms>0), valid_from timestamptz NOT NULL, valid_until timestamptz, license_reference varchar(500) NOT NULL, created_at timestamptz NOT NULL DEFAULT now(), CHECK(valid_until IS NULL OR valid_until>valid_from)
```

### post_music
```sql
post_id uuid PRIMARY KEY REFERENCES posts(id) ON DELETE CASCADE, track_id uuid NOT NULL REFERENCES music_tracks(id) ON DELETE RESTRICT, start_ms integer NOT NULL DEFAULT 0 CHECK(start_ms>=0), duration_ms integer NOT NULL CHECK (duration_ms>0), volume numeric(4,3) NOT NULL DEFAULT 1 CHECK(volume BETWEEN 0 AND 1), created_at timestamptz NOT NULL DEFAULT now()
```

### stories
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, caption varchar(500), visibility varchar(30) NOT NULL DEFAULT 'PUBLIC' CHECK (visibility IN ('PUBLIC','FOLLOWERS')), allow_replies boolean NOT NULL DEFAULT true, views_count bigint NOT NULL DEFAULT 0 CHECK (views_count>=0), expires_at timestamptz NOT NULL DEFAULT (now()+interval '24 hours'), created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), CHECK(expires_at=created_at+interval '24 hours')
```

### story_media
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), story_id uuid NOT NULL REFERENCES stories(id) ON DELETE CASCADE, media_id uuid NOT NULL REFERENCES media_assets(id) ON DELETE RESTRICT, duration_ms integer NOT NULL CHECK (duration_ms>0), sort_order smallint NOT NULL DEFAULT 0 CHECK(sort_order>=0), created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(story_id,sort_order)
```

### story_views
```sql
story_id uuid NOT NULL REFERENCES stories(id) ON DELETE CASCADE, viewer_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, viewed_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (story_id,viewer_id)
```

### story_reactions
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), story_id uuid NOT NULL REFERENCES stories(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, reaction varchar(32) NOT NULL, created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(story_id,user_id)
```

### story_music
```sql
story_id uuid PRIMARY KEY REFERENCES stories(id) ON DELETE CASCADE, track_id uuid NOT NULL REFERENCES music_tracks(id) ON DELETE RESTRICT, start_ms integer NOT NULL DEFAULT 0 CHECK(start_ms>=0), duration_ms integer NOT NULL CHECK (duration_ms>0), created_at timestamptz NOT NULL DEFAULT now()
```

### reel_views
```sql
post_id uuid NOT NULL REFERENCES posts(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, view_count bigint NOT NULL DEFAULT 1 CHECK(view_count>0), watch_time_ms bigint NOT NULL DEFAULT 0 CHECK (watch_time_ms>=0), completed_count bigint NOT NULL DEFAULT 0 CHECK (completed_count>=0), first_viewed_at timestamptz NOT NULL DEFAULT now(), last_viewed_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY(post_id,user_id), CHECK(completed_count<=view_count), CHECK(last_viewed_at>=first_viewed_at)
```

### conversations
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), conversation_type varchar(30) NOT NULL DEFAULT 'DIRECT' CHECK (conversation_type IN ('DIRECT')), direct_user_low_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, direct_user_high_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, created_by uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), last_message_at timestamptz, UNIQUE(direct_user_low_id,direct_user_high_id), CHECK(direct_user_low_id<direct_user_high_id), CHECK(created_by IN (direct_user_low_id,direct_user_high_id))
```

### conversation_members
```sql
conversation_id uuid NOT NULL REFERENCES conversations(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, joined_at timestamptz NOT NULL DEFAULT now(), left_at timestamptz, muted_until timestamptz, last_read_at timestamptz, is_archived boolean NOT NULL DEFAULT false, PRIMARY KEY(conversation_id,user_id)
```

### messages
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), conversation_id uuid NOT NULL REFERENCES conversations(id) ON DELETE CASCADE, sender_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, client_message_id uuid NOT NULL, message_type varchar(30) NOT NULL CHECK (message_type IN ('TEXT','IMAGE','VIDEO','POST_SHARE','STORY_REPLY')), content text, reply_to_id uuid, shared_post_id uuid REFERENCES posts(id) ON DELETE RESTRICT, story_id uuid REFERENCES stories(id) ON DELETE RESTRICT, created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now(), deleted_at timestamptz, is_active smallint NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)), CHECK ((is_active=0) = (deleted_at IS NOT NULL)), UNIQUE(sender_id,client_message_id), UNIQUE(id,conversation_id), FOREIGN KEY(conversation_id,sender_id) REFERENCES conversation_members(conversation_id,user_id), FOREIGN KEY(reply_to_id,conversation_id) REFERENCES messages(id,conversation_id), CHECK(reply_to_id IS DISTINCT FROM id), CHECK(message_type<>'TEXT' OR nullif(trim(content),'') IS NOT NULL), CHECK((message_type='POST_SHARE')=(shared_post_id IS NOT NULL)), CHECK((message_type='STORY_REPLY')=(story_id IS NOT NULL))
```

### message_media
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), message_id uuid NOT NULL REFERENCES messages(id) ON DELETE CASCADE, media_id uuid NOT NULL REFERENCES media_assets(id) ON DELETE RESTRICT, sort_order smallint NOT NULL DEFAULT 0 CHECK(sort_order>=0), created_at timestamptz NOT NULL DEFAULT now(), UNIQUE(message_id,sort_order)
```

### message_receipts
```sql
message_id uuid NOT NULL REFERENCES messages(id) ON DELETE CASCADE, user_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, delivered_at timestamptz, read_at timestamptz, PRIMARY KEY(message_id,user_id), CHECK(read_at IS NULL OR (delivered_at IS NOT NULL AND read_at>=delivered_at))
```

### notifications
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), recipient_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE, actor_id uuid REFERENCES users(id) ON DELETE SET NULL, notification_type varchar(30) NOT NULL CHECK (notification_type IN ('LIKE','COMMENT','FOLLOW','FOLLOW_REQUEST','STORY_REACTION','MESSAGE')), post_id uuid REFERENCES posts(id) ON DELETE CASCADE, comment_id uuid REFERENCES comments(id) ON DELETE CASCADE, story_id uuid REFERENCES stories(id) ON DELETE CASCADE, message_id uuid REFERENCES messages(id) ON DELETE CASCADE, follow_id uuid REFERENCES follows(id) ON DELETE CASCADE, read_at timestamptz, created_at timestamptz NOT NULL DEFAULT now(), CHECK(num_nonnulls(post_id,comment_id,story_id,message_id,follow_id)=1), CHECK(CASE notification_type WHEN 'LIKE' THEN post_id IS NOT NULL WHEN 'COMMENT' THEN comment_id IS NOT NULL WHEN 'FOLLOW' THEN follow_id IS NOT NULL WHEN 'FOLLOW_REQUEST' THEN follow_id IS NOT NULL WHEN 'STORY_REACTION' THEN story_id IS NOT NULL WHEN 'MESSAGE' THEN message_id IS NOT NULL ELSE false END)
```

### notification_preferences
```sql
user_id uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE, push_enabled boolean NOT NULL DEFAULT true, likes_enabled boolean NOT NULL DEFAULT true, comments_enabled boolean NOT NULL DEFAULT true, follows_enabled boolean NOT NULL DEFAULT true, messages_enabled boolean NOT NULL DEFAULT true, stories_enabled boolean NOT NULL DEFAULT true, updated_at timestamptz NOT NULL DEFAULT now()
```

### reports
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), reporter_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, reported_user_id uuid REFERENCES users(id) ON DELETE RESTRICT, post_id uuid REFERENCES posts(id) ON DELETE RESTRICT, comment_id uuid REFERENCES comments(id) ON DELETE RESTRICT, story_id uuid REFERENCES stories(id) ON DELETE RESTRICT, message_id uuid REFERENCES messages(id) ON DELETE RESTRICT, reason varchar(50) NOT NULL, description varchar(2000), status varchar(30) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','REVIEWING','RESOLVED','DISMISSED')), created_at timestamptz NOT NULL DEFAULT now(), resolved_at timestamptz, CHECK(num_nonnulls(reported_user_id,post_id,comment_id,story_id,message_id)=1), CHECK((status IN ('RESOLVED','DISMISSED'))=(resolved_at IS NOT NULL))
```

### moderation_actions
```sql
id uuid PRIMARY KEY DEFAULT uuidv7(), report_id uuid NOT NULL REFERENCES reports(id) ON DELETE RESTRICT, moderator_id uuid NOT NULL REFERENCES users(id) ON DELETE RESTRICT, action_type varchar(30) NOT NULL CHECK (action_type IN ('DISMISS','WARN','REMOVE_CONTENT','SUSPEND_ACCOUNT','BAN_ACCOUNT','RESTORE_CONTENT')), reason text NOT NULL, expires_at timestamptz, created_at timestamptz NOT NULL DEFAULT now()
```

## Application invariants

Enforce privacy, blocks, media ownership/readiness and media cardinality, publication authorization, licensing territory and validity, active conversation membership, account deletion and retention in service transactions. Counters are application-maintained; reconcile periodically. Prevent cycles in comment/reply trees and token rotation. Treat post type, conversation pair and track duration as immutable after use or revalidate dependents. Restrict moderation actions to authorized staff and append-only privileges. Use a durable delivery mechanism before production. No real media or usable passwords are seeded. ERD overview uses generic one-to-many connectors; SQL is authoritative for optionality and uniqueness. HTML diagram needs internet for Mermaid; table browser works offline.

## Verification

SQL has not been executed against PostgreSQL in this environment. Run with psql -v ON_ERROR_STOP=1 and verify constraints before integrating.
