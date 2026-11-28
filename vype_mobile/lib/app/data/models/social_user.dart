class SocialUser {
  const SocialUser({
    required this.id,
    required this.username,
    required this.displayName,
    this.followStatus,
  });
  final String id;
  final String username;
  final String displayName;
  final String? followStatus;
  factory SocialUser.fromJson(Map<String, dynamic> json) => SocialUser(
    id: json['id'].toString(),
    username: json['username']?.toString() ?? '',
    displayName:
        json['displayName']?.toString() ?? json['username']?.toString() ?? '',
    followStatus: json['followStatus']?.toString(),
  );
}
