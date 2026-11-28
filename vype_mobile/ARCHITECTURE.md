# VYPE mobile architecture

The app is a GetX feature-based modular client. `app/routes` owns named routes and session protection; `app/core` contains cross-cutting platform/network concerns; `app/data` owns DTO-style models and API repositories; and `app/features/<feature>` owns each feature's binding, controller, and views.

## Navigation

- `AppRoutes` is the single route-name catalog.
- `AppPages` owns route-to-feature mapping.
- `InitialBinding` registers shared dependencies once.
- `AuthMiddleware` restores secure storage and redirects unauthenticated access to `/sign-in`.
- `DashboardView` retains the five Figma tabs: Home, Explore, Create, Reels, and Profile.

## Data and security

`TokenStorage` wraps `flutter_secure_storage`. `DioClient` is the only Dio construction point and installs `JwtInterceptor`, which attaches the stored access token to protected requests. Feature controllers use repositories rather than Dio directly.

Existing endpoint paths and request payloads are preserved in `AuthRepository`, `ProfileRepository`, `SocialRepository`, and `PostRepository`.
