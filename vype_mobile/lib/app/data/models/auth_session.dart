class AuthSession {
  const AuthSession({required this.accessToken, this.refreshToken, this.user});
  final String accessToken;
  final String? refreshToken;
  final Map<String, dynamic>? user;

  factory AuthSession.fromJson(Map<String, dynamic> json) => AuthSession(
    accessToken: json['accessToken']?.toString() ?? '',
    refreshToken: json['refreshToken']?.toString(),
    user: json['user'] is Map<String, dynamic>
        ? Map<String, dynamic>.from(json['user'] as Map)
        : null,
  );
}
