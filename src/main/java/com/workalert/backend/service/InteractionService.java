package com.workalert.backend.service;

public interface InteractionService {
  void likePost(Long userId, Long postId);

  void unlikePost(Long userId, Long postId);

  void likeComment(Long userId, Long commentId);

  void unlikeComment(Long userId, Long commentId);

  void sharePost(Long userId, Long postId);
}
