class UserProfile {
  const UserProfile({
    required this.username,
    required this.displayName,
    this.bio,
    this.postsCount = 0,
    this.followersCount = 0,
    this.followingCount = 0,
  });
  final String username;
  final String displayName;
  final String? bio;
  final int postsCount;
  final int followersCount;
  final int followingCount;

  factory UserProfile.fromJson(Map<String, dynamic> json) {
    final profile = Map<String, dynamic>.from(
      json['profile'] as Map? ?? const {},
    );
    return UserProfile(
      username: json['username']?.toString() ?? '',
      displayName:
          profile['displayName']?.toString() ??
          json['username']?.toString() ??
          '',
      bio: profile['bio']?.toString(),
      postsCount: (profile['postsCount'] as num?)?.toInt() ?? 0,
      followersCount: (profile['followersCount'] as num?)?.toInt() ?? 0,
      followingCount: (profile['followingCount'] as num?)?.toInt() ?? 0,
    );
  }
}
