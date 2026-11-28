# VYPE Media endpoints

Base path: `/api/v1/media`

All endpoints require a JWT access token. Media objects are private in Cloudflare R2 and every operation is restricted to the asset owner.

```http
Authorization: Bearer <access-token>
```

## Endpoint summary

| Method | Path | Description |
|---|---|---|
| `POST` | `/media` | Validate and upload an image or video |
| `GET` | `/media` | List the current user's active media |
| `GET` | `/media/{mediaId}` | Get owned media metadata |
| `GET` | `/media/{mediaId}/url` | Create a short-lived presigned download URL |
| `GET` | `/media/{mediaId}/content` | Redirect to a short-lived presigned URL |
| `DELETE` | `/media/{mediaId}` | Delete the R2 object and soft-delete its record |

## Upload media

### `POST /api/v1/media`

Content type: `multipart/form-data`

| Part | Type | Required |
|---|---|---:|
| `file` | Binary image or video | Yes |

Example:

```bash
curl -X POST http://localhost:8080/api/v1/media \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -F "file=@photo.jpg;type=image/jpeg"
```

Returns `201 Created`:

```json
{
  "id": "00000000-0000-7000-8000-000000000100",
  "mediaType": "IMAGE",
  "mimeType": "image/jpeg",
  "fileSize": 245760,
  "width": 1080,
  "height": 1080,
  "durationMs": null,
  "checksum": "sha256-hex-value",
  "status": "READY",
  "createdAt": "2026-11-28T12:00:00Z",
  "updatedAt": "2026-11-28T12:00:00Z"
}
```

### Supported formats

| Media | MIME types | Default maximum |
|---|---|---:|
| Image | `image/jpeg`, `image/png`, `image/gif` | 10 MB |
| Video | `video/mp4`, `video/quicktime`, `video/webm` | 100 MB |

The API checks the MIME type, binary file signature, file size, SHA-256 checksum, and image dimensions. Image uploads are limited to 40 million pixels by default. Limits are configurable through R2 environment settings.

Client filenames are never used as object keys. The API creates isolated keys under the authenticated user's namespace.

## List media

### `GET /api/v1/media?page=0&size=20`

`page` is zero-based. `size` must be between 1 and 100. Results are ordered newest first.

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

## Media metadata

### `GET /api/v1/media/{mediaId}`

Returns metadata only when the authenticated user owns the active asset. Other users receive `404 Not Found`.

## Presigned retrieval

### `GET /api/v1/media/{mediaId}/url`

Only `READY` assets may be signed.

```json
{
  "url": "https://r2.example/presigned-url",
  "expiresAt": "2026-11-28T12:10:00Z"
}
```

The default lifetime is 10 minutes and can be changed with `R2_PRESIGN_TTL`.

### `GET /api/v1/media/{mediaId}/content`

Returns `302 Found` with the presigned R2 URL in the `Location` header.

## Delete media

### `DELETE /api/v1/media/{mediaId}`

Deletes the private R2 object, clears it as the owner's avatar when applicable, and applies the `deleted_at`/`is_active` soft-delete convention. Returns `204 No Content`.

## Failure handling and cleanup

Uploads are first recorded as `PENDING`. Successful uploads become `READY`; failures become `FAILED`. A scheduled UTC cleanup removes failed R2 objects and soft-deletes their database records in batches.

R2 errors return `502 Bad Gateway` without exposing provider credentials or internal error details.

## Environment variables

Required:

- `R2_ENDPOINT`
- `R2_ACCESS_KEY_ID`
- `R2_SECRET_ACCESS_KEY`
- `R2_BUCKET`

Optional limits and scheduling values are documented in `.env.example`.
