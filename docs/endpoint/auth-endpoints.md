# VYPE API endpoints

Base path: `/api/v1`

Requests and responses use JSON. Protected endpoints require:

```http
Authorization: Bearer <access-token>
```

## Authentication

| Method | Path | Auth | Description |
|---|---|---:|---|
| `POST` | `/auth/register` | No | Register a pending account and send a verification email |
| `POST` | `/auth/login` | No | Log in with an email or username |
| `POST` | `/auth/refresh` | No | Rotate a refresh token and issue a new token pair |
| `POST` | `/auth/logout` | No | Revoke the supplied refresh token |
| `POST` | `/auth/verify-email` | No | Verify an email address |
| `POST` | `/auth/resend-verification` | No | Send a new verification token when eligible |
| `POST` | `/auth/forgot-password` | No | Request a password-reset email |
| `POST` | `/auth/reset-password` | No | Reset a password with a valid token |

### Register

```json
{
  "username": "sem",
  "email": "sem@gmail.com",
  "password": "secure-password",
  "displayName": "sem"
}
```

Returns `201 Created`. Usernames must contain 3–30 letters, numbers, periods, or underscores. Passwords must contain at least 8 characters and must not exceed 72 UTF-8 bytes.

### Login

```json
{
  "identifier": "sem@gmail.com",
  "password": "secure-password",
  "device": {
    "installationId": "device-installation-id",
    "deviceName": "sem's phone",
    "platform": "IOS",
    "appVersion": "1.0.0",
    "fcmToken": "optional-fcm-token"
  }
}
```

`platform` is `IOS` or `ANDROID`. A successful login returns:

```json
{
  "accessToken": "jwt",
  "refreshToken": "opaque-token",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {}
}
```

### Refresh and logout

```json
{
  "refreshToken": "opaque-token"
}
```

Refresh returns a new access token and refresh token. The previous refresh token becomes invalid. Logout returns `204 No Content`.

### Verify email

```json
{
  "token": "verification-token"
}
```

### Resend verification and forgot password

```json
{
  "email": "sem@gmail.com"
}
```

Both endpoints return a generic response so account existence is not disclosed.

### Reset password

```json
{
  "token": "reset-token",
  "newPassword": "new-secure-password"
}
```

Resetting a password revokes the user's active refresh tokens.

## Users

| Method | Path | Auth | Description |
|---|---|---:|---|
| `GET` | `/users/by-username/{username}` | No | Get a public user profile |
| `GET` | `/users/me` | Yes | Get the authenticated account and profile |
| `PATCH` | `/users/me/profile` | Yes | Update profile fields |
| `GET` | `/users/me/settings` | Yes | Get account preferences |
| `PATCH` | `/users/me/settings` | Yes | Update account preferences |
| `PATCH` | `/users/me/account` | Yes | Change username or email |
| `POST` | `/users/me/change-password` | Yes | Change the account password |
| `DELETE` | `/users/me` | Yes | Soft-delete the account |

### Update profile

All fields are optional. Use the corresponding `clear...` flag to remove a nullable value.

```json
{
  "displayName": "sem",
  "bio": "Hello VYPE",
  "clearBio": false,
  "website": "https://gmail.com",
  "clearWebsite": false,
  "avatarMediaId": "00000000-0000-7000-8000-000000000001",
  "clearAvatar": false,
  "gender": "unspecified",
  "clearGender": false,
  "dateOfBirth": "2000-01-01",
  "clearDateOfBirth": false
}
```

### Update settings

```json
{
  "privateAccount": false,
  "showOnlineStatus": true,
  "allowMessages": "EVERYONE",
  "allowStoryReplies": "FOLLOWERS",
  "allowComments": "EVERYONE",
  "theme": "SYSTEM",
  "language": "en"
}
```

Audience values are `EVERYONE`, `FOLLOWERS`, or `NONE`. Theme values are `LIGHT`, `DARK`, or `SYSTEM`.

### Update account

The current password is required. Changing the email returns the account to `PENDING`, revokes active refresh tokens, and sends a new verification email.

```json
{
  "currentPassword": "secure-password",
  "username": "sem.new",
  "email": "sem.new@gmail.com"
}
```

### Change password

```json
{
  "currentPassword": "secure-password",
  "newPassword": "new-secure-password"
}
```

### Delete account

`DELETE /users/me` returns `204 No Content`. The user is marked `DEACTIVATED`, active refresh tokens and devices are revoked, and the record is retained as a soft-deleted account.

## Errors

Errors use this structure:

```json
{
  "timestamp": "2026-11-28T12:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/v1/auth/register",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}
```

Common status codes are `400` for invalid requests, `401` for missing or invalid authentication, `403` for unavailable account actions, `404` for missing resources, `409` for conflicts, and `500` for unexpected errors.
