# VYPE --- Development Roadmap

**Progress:** 5 / 15 phases (33%) \| **Remaining:** 10 phases

**Architecture:** Spring Boot modular monolith, Java 21, PostgreSQL, Redis, Cloudflare R2, Docker, Nginx, Flutter, GetX, Dio and FCM.

Completion is based on reported implementation, not verified builds or tests. Progress counts phases equally, not engineering effort.

## Phase 01 --- Project Setup, Database & Docker

**Status:** Completed (reported)

-   [x] UI/UX design in Figma
-   [x] Spring Boot modular monolith
-   [x] PostgreSQL schema (38 tables), indexes and seed data
-   [x] Docker, Redis, pgAdmin and Nginx
-   [x] README and database setup

## Phase 02 --- Authentication & User

**Status:** Completed (reported)

-   [x] JWT access and refresh tokens
-   [x] Registration, login and logout
-   [x] Email verification and password reset
-   [x] Profiles, settings and soft delete

## Phase 03 --- Social Connections

**Status:** Completed (reported)

-   [x] Follow and unfollow
-   [x] Followers and following
-   [x] Block and unblock
-   [x] User search and private profile access

## Phase 04 --- Media Storage

**Status:** Completed (reported)

-   [x] Cloudflare R2 / S3 integration
-   [x] Secure upload and signed URLs
-   [x] File validation and media metadata
-   [x] Media access control and cleanup

## Phase 05 --- Posts & Carousel

**Status:** Completed (implemented)

-   [x] Create, edit and soft-delete posts
-   [x] Multiple images and videos
-   [x] Captions, hashtags and visibility

## Phase 06 --- Feed & Interactions

**Status:** Pending

-   [ ] Following feed and pagination
-   [ ] Likes, comments and comment likes
-   [ ] Bookmarks and shares
-   [ ] Privacy and block filtering

## Phase 07 --- Stories

**Status:** Pending

-   [ ] Photo and video stories
-   [ ] 24-hour expiration
-   [ ] Views and reactions
-   [ ] Story privacy

## Phase 08 --- Music Integration

**Status:** Pending

-   [ ] Artist and track catalog
-   [ ] License and availability checks
-   [ ] Attach authorized music to stories and posts

## Phase 09 --- Reels

**Status:** Pending

-   [ ] Short video posts
-   [ ] Playback feed and view tracking
-   [ ] Music and interaction integration

## Phase 10 --- Explore & Search

**Status:** Pending

-   [ ] User, hashtag and post search
-   [ ] Trending content and discovery
-   [ ] Pagination and visibility filtering

## Phase 11 --- Notifications

**Status:** Pending

-   [ ] In-app notifications
-   [ ] Firebase Cloud Messaging and device tokens
-   [ ] Notification preferences and read status

## Phase 12 --- Direct Messaging

**Status:** Pending

-   [ ] Conversations and members
-   [ ] WebSocket messaging
-   [ ] Media attachments and delivery/read receipts
-   [ ] Membership and block checks

## Phase 13 --- Reports & Moderation

**Status:** Pending

-   [ ] Report users and content
-   [ ] Moderation actions and access control
-   [ ] Audit history

## Phase 14 --- Flutter Mobile Application

**Status:** Pending

-   [ ] GetCLI, GetX and Dio setup
-   [ ] Authentication and secure token storage
-   [ ] Implement Figma screens and connect all APIs
-   [ ] Feed, posts, stories, reels, explore, chat and settings
-   [ ] Android and iOS integration

## Phase 15 --- Testing, Security & Deployment

**Status:** Pending

-   [ ] Unit, integration and end-to-end tests
-   [ ] Review authorization, token security and rate limits
-   [ ] Production secrets, HTTPS and database backups
-   [ ] CI/CD, monitoring and mobile release preparation

## Development Rules

-   Read `docs/` and `database/schema.sql` before implementing modules.
-   Preserve the existing schema unless changes are explicitly approved.
-   Use `/api/v1/`, consistent API responses, JWT authorization and existing soft-delete conventions.
-   Keep the modular monolith architecture.
-   Do not run builds or tests during implementation unless requested; verification is required before release.

## Next Action

Implement Phase 05: Posts & Carousel.
