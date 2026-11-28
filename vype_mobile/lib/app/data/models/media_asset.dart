class MediaAsset {
  const MediaAsset({
    required this.id,
    required this.mediaType,
    required this.mimeType,
    required this.status,
    this.url,
    this.width,
    this.height,
    this.durationMs,
  });
  final String id;
  final String mediaType;
  final String mimeType;
  final String status;
  final String? url;
  final int? width;
  final int? height;
  final int? durationMs;

  factory MediaAsset.fromJson(Map<String, dynamic> json) => MediaAsset(
    id: json['id']?.toString() ?? '',
    mediaType: json['mediaType']?.toString() ?? '',
    mimeType: json['mimeType']?.toString() ?? '',
    status: json['status']?.toString() ?? '',
    url: json['url']?.toString(),
    width: (json['width'] as num?)?.toInt(),
    height: (json['height'] as num?)?.toInt(),
    durationMs: (json['durationMs'] as num?)?.toInt(),
  );
}
