# VYPE Social endpoints

Base path: `/api/v1`

All Social endpoints use JSON and require a JWT access token unless marked public.

```http
Authorization: Bearer <access-token>
```

## Endpoint summary

| Method | Path | Auth | Description |
|---|---|---:|---|
| `GET` | `/users/by-username/{username}` | Optional | View a public or private profile |
| `GET` | `/social/users/search` | Yes | Search visible users |
| `POST` | `/social/users/{userId}/follow` | Yes | Follow a public account or request a private account |
| `DELETE` | `/social/users/{userId}/follow` | Yes | Unfollow or cancel a pending request |
| `GET` | `/social/users/{userId}/followers` | Yes | List accepted followers |
| `GET` | `/social/users/{userId}/following` | Yes | List accepted following accounts |
| `GET` | `/social/follow-requests` | Yes | List incoming pending requests |
| `POST` | `/social/follow-requests/{requestId}/accept` | Yes | Accept a pending request |
| `DELETE` | `/social/follow-requests/{requestId}` | Yes | Reject a pending request |
| `POST` | `/social/users/{userId}/block` | Yes | Block a user |
| `DELETE` | `/social/users/{userId}/block` | Yes | Unblock a user |
| `GET` | `/social/blocks` | Yes | List blocked users |

## Pagination

List and search endpoints accept these query parameters:

| Parameter | Default | Rules |
|---|---:|---|
| `page` | `0` | Zero-based, non-negative |
| `size` | `20` | Between `1` and `100` |

Paginated responses use this structure:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

## Profile access

### `GET /users/by-username/{username}`

The endpoint is public, but an optional bearer token enables relationship-aware access.

```json
{
  "id": "00000000-0000-7000-8000-000000000002",
  "username": "sem",
  "displayName": "sem",
  "bio": "Hello VYPE",
  "website": "https://example.com",
  "avatarMediaId": null,
  "followersCount": 12,
  "followingCount": 8,
  "postsCount": 4,
  "privateAccount": false,
  "canViewContent": true,
  "followStatus": "ACCEPTED",
  "followsViewer": false,
  "createdAt": "2026-11-28T12:00:00Z"
}
```

For a private account, `bio` and `website` are `null` and `postsCount` is `0` unless the viewer owns the account or is an accepted follower. `canViewContent` reports whether private content is accessible.

If either user has blocked the other, authenticated profile access returns `404 Not Found`.

## User search

### `GET /social/users/search?query=sem&page=0&size=20`

The query must contain between 1 and 100 non-blank characters. The authenticated user and users blocked in either direction are excluded.

Each result contains:

```json
{
  "id": "00000000-0000-7000-8000-000000000002",
  "username": "sem",
  "displayName": "sem",
  "avatarMediaId": null,
  "privateAccount": true,
  "followStatus": "PENDING",
  "followsViewer": false
}
```

`followStatus` is `PENDING`, `ACCEPTED`, or `null` when the viewer has no outgoing relationship.

## Follow and unfollow

### `POST /social/users/{userId}/follow`

Public accounts are followed immediately with status `ACCEPTED`. Private accounts create a `PENDING` request.

```json
{
  "id": "00000000-0000-7000-8000-000000000010",
  "user": {
    "id": "00000000-0000-7000-8000-000000000002",
    "username": "sem",
    "displayName": "sem",
    "avatarMediaId": null,
    "privateAccount": true,
    "followStatus": "PENDING",
    "followsViewer": false
  },
  "status": "PENDING",
  "acceptedAt": null,
  "createdAt": "2026-11-28T12:00:00Z"
}
```

Self-following returns `400`. An existing pending or accepted relationship returns `409`. A block in either direction returns `403`.

### `DELETE /social/users/{userId}/follow`

Removes an accepted follow or cancels a pending request. Returns `204 No Content`. Repeating the request is safe and also returns `204`.

## Followers and following

### `GET /social/users/{userId}/followers`

### `GET /social/users/{userId}/following`

Only accepted relationships are returned. Blocked and soft-deleted users are excluded.

For private accounts, the lists are available only to the account owner and accepted followers. Other viewers receive `403 Forbidden`.

## Follow requests

### `GET /social/follow-requests`

Returns the authenticated user's incoming `PENDING` requests in newest-first order.

### `POST /social/follow-requests/{requestId}/accept`

Accepts a request, updates follower counters, and returns a follow response with status `ACCEPTED`.

### `DELETE /social/follow-requests/{requestId}`

Rejects a request and returns `204 No Content`. Only the request recipient can accept or reject it.

## Blocks

### `POST /social/users/{userId}/block`

Blocking removes accepted or pending follow relationships in both directions and updates counters.

```json
{
  "id": "00000000-0000-7000-8000-000000000020",
  "user": {
    "id": "00000000-0000-7000-8000-000000000002",
    "username": "sem",
    "displayName": "sem",
    "avatarMediaId": null,
    "privateAccount": true,
    "followStatus": null,
    "followsViewer": false
  },
  "createdAt": "2026-11-28T12:00:00Z"
}
```

Self-blocking returns `400`. Repeating a block returns `409`.

### `DELETE /social/users/{userId}/block`

Removes the authenticated user's outgoing block and returns `204 No Content`. Previous follow relationships are not restored.

### `GET /social/blocks`

Returns the authenticated user's blocked accounts in newest-first order.

## Account deletion

Soft-deleting an account removes its follow relationships and blocks. Accepted follower and following counters are adjusted atomically.

## Errors

```json
{
  "timestamp": "2026-11-28T12:00:00Z",
  "status": 409,
  "code": "FOLLOW_EXISTS",
  "message": "A follow relationship already exists",
  "path": "/api/v1/social/users/00000000-0000-7000-8000-000000000002/follow",
  "fieldErrors": {}
}
```

Common Social error codes include `SELF_RELATIONSHIP`, `FOLLOW_EXISTS`, `BLOCK_EXISTS`, `REQUEST_PROCESSED`, `INVALID_QUERY`, and `INVALID_PAGE`.
