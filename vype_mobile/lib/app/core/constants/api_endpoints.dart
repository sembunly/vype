/// Canonical HTTP paths exposed by the VYPE Spring Boot API.
///
/// [baseUrl] is the only environment-specific value. Supply it at launch with
/// `--dart-define=VYPE_API_URL=https://api.example.com/api/v1`.
abstract final class ApiEndpoints {
  ApiEndpoints._();

  static const baseUrl = String.fromEnvironment(
    'VYPE_API_URL',
    defaultValue: 'http://10.0.2.2:8080/api/v1',
  );

  static const _auth = '/auth';
  static const _users = '/users';
  static const _media = '/media';
  static const _posts = '/posts';
  static const _social = '/social';

  // Authentication
  static const authRegister = '$_auth/register';
  static const authLogin = '$_auth/login';
  static const authRefresh = '$_auth/refresh';
  static const authLogout = '$_auth/logout';
  static const authVerifyEmail = '$_auth/verify-email';
  static const authResendVerification = '$_auth/resend-verification';
  static const authForgotPassword = '$_auth/forgot-password';
  static const authResetPassword = '$_auth/reset-password';

  // Current user and profiles
  static const currentUser = '$_users/me';
  static const currentUserProfile = '$currentUser/profile';
  static const currentUserSettings = '$currentUser/settings';
  static const currentUserAccount = '$currentUser/account';
  static const currentUserChangePassword = '$currentUser/change-password';
  static String userByUsername(String username) =>
      '$_users/by-username/${Uri.encodeComponent(username)}';
  static String userPosts(String userId) =>
      '$_users/${Uri.encodeComponent(userId)}/posts';

  // Media
  static const media = _media;
  static String mediaById(String mediaId) =>
      '$_media/${Uri.encodeComponent(mediaId)}';
  static String mediaUrl(String mediaId) => '${mediaById(mediaId)}/url';
  static String mediaContent(String mediaId) => '${mediaById(mediaId)}/content';

  // Posts
  static const posts = _posts;
  static String postById(String postId) =>
      '$_posts/${Uri.encodeComponent(postId)}';

  // Social
  static const socialUserSearch = '$_social/users/search';
  static const socialFollowRequests = '$_social/follow-requests';
  static const socialBlocks = '$_social/blocks';
  static String socialFollow(String userId) =>
      '$_social/users/${Uri.encodeComponent(userId)}/follow';
  static String socialFollowers(String userId) =>
      '$_social/users/${Uri.encodeComponent(userId)}/followers';
  static String socialFollowing(String userId) =>
      '$_social/users/${Uri.encodeComponent(userId)}/following';
  static String socialFollowRequest(String requestId) =>
      '$socialFollowRequests/${Uri.encodeComponent(requestId)}';
  static String socialAcceptFollowRequest(String requestId) =>
      '${socialFollowRequest(requestId)}/accept';
  static String socialBlock(String userId) =>
      '$_social/users/${Uri.encodeComponent(userId)}/block';
}
