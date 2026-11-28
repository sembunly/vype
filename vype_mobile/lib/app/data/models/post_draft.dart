class PostDraft {
  const PostDraft({
    required this.caption,
    required this.visibility,
    required this.allowComments,
  });
  final String caption;
  final String visibility;
  final bool allowComments;
}
