# VYPE Post endpoints

Base path: `/api/v1`. All post endpoints require a JWT access token.

Media is uploaded first through `POST /api/v1/media`. A post may reference one to twenty owned, active `READY` image or video assets; audio assets and another user's assets are rejected. Post media remains private in Cloudflare R2. Every readable post response includes a short-lived presigned `url` only after visibility checks succeed.

## Endpoint summary

| Method | Path | Description |
|---|---|---|
| `POST` | `/posts` | Create and publish a post or carousel |
| `GET` | `/posts/{postId}` | Get a post visible to the viewer |
| `PATCH` | `/posts/{postId}` | Update an owned post |
| `DELETE` | `/posts/{postId}` | Soft-delete an owned post |
| `GET` | `/users/{userId}/posts` | List posts visible to the viewer |

## Create a post

### `POST /api/v1/posts`

`media` is ordered as sent and has between one and twenty items. A single item creates an image or video post; multiple items create a carousel. Posts are published immediately with type `POST` (reels are handled in Phase 09).

```json
{
  "caption": "Sunset at the river #Cambodia",
  "locationName": "Phnom Penh",
  "latitude": 11.5564,
  "longitude": 104.9282,
  "visibility": "FOLLOWERS",
  "allowComments": true,
  "hideLikeCount": false,
  "media": [
    { "mediaId": "00000000-0000-7000-8000-000000000100", "altText": "Sunset over the river" },
    { "mediaId": "00000000-0000-7000-8000-000000000101" }
  ],
  "hashtags": ["travel", "phnompenh"]
}
```

Captions may be empty. Latitude and longitude are optional, but must be supplied together. Hashtags are collected from caption tags and the optional `hashtags` field, normalized case-insensitively, deduplicated, and limited to 30. A hashtag may contain letters, numbers, and underscores and is returned without `#`.

Returns `201 Created`:

```json
{
  "id": "00000000-0000-7000-8000-000000000200",
  "author": { "id": "00000000-0000-7000-8000-000000000002", "username": "sem" },
  "caption": "Sunset at the river #Cambodia",
  "locationName": "Phnom Penh",
  "latitude": 11.5564,
  "longitude": 104.9282,
  "visibility": "FOLLOWERS",
  "allowComments": true,
  "hideLikeCount": false,
  "likesCount": 0,
  "commentsCount": 0,
  "sharesCount": 0,
  "hashtags": ["cambodia", "phnompenh", "travel"],
  "media": [{ "id": "00000000-0000-7000-8000-000000000100", "mediaType": "IMAGE", "mimeType": "image/jpeg", "width": 1080, "height": 1080, "durationMs": null, "altText": "Sunset over the river", "sortOrder": 0, "url": "https://..." }],
  "publishedAt": "2026-11-28T12:00:00Z",
  "createdAt": "2026-11-28T12:00:00Z",
  "updatedAt": "2026-11-28T12:00:00Z"
}
```

## Read and list posts

### `GET /api/v1/posts/{postId}`

Returns an active, published post only when the viewer is allowed to see it. Unavailable posts return `404 Not Found` so private visibility is not disclosed.

### `GET /api/v1/users/{userId}/posts?page=0&size=20`

Uses zero-based pagination. `size` must be between 1 and 100. Results are newest published posts first and use the standard response:

```json
{ "content": [], "page": 0, "size": 20, "totalElements": 0, "totalPages": 0, "first": true, "last": true }
```

`PUBLIC` posts are shown to allowed viewers, `FOLLOWERS` posts only to accepted followers, and `ONLY_ME` posts only to the owner. A private account's post list is available only to the owner or an accepted follower. A block in either direction hides individual posts and makes a user's post list return `404`.

## Update a post

### `PATCH /api/v1/posts/{postId}`

Only the owner may update. All fields are optional. `media`, when present, replaces the complete ordered media list and must still contain one to twenty valid owned assets. Use `clearCaption`, `clearLocation`, or `clearLocationCoordinates` to clear those values. Updating a caption or explicit hashtags recalculates the post's hashtags.

```json
{
  "caption": "Updated caption #newtag",
  "visibility": "PUBLIC",
  "media": [{ "mediaId": "00000000-0000-7000-8000-000000000101", "altText": "New cover" }]
}
```

Returns the updated post response. Non-owners and deleted posts receive `404 Not Found`.

## Delete a post

### `DELETE /api/v1/posts/{postId}`

Only the owner may delete. The post is soft-deleted using `deleted_at` and `is_active`, removed from normal reads, and no longer contributes to the author's post count or hashtag counts. It returns `204 No Content`.

## Errors

Validation errors follow the common API error envelope. Post-specific codes include `INVALID_MEDIA`, `DUPLICATE_MEDIA`, `INVALID_HASHTAG`, `TOO_MANY_HASHTAGS`, `INVALID_LOCATION`, and `INVALID_PAGE`.
