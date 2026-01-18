package com.workalert.backend.service.impl;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.mapper.CommentLikeMapper;
import com.workalert.backend.mapper.PostLikeMapper;
import com.workalert.backend.mapper.PostShareMapper;
import com.workalert.backend.service.InteractionService;
import org.springframework.stereotype.Service;

@Service
public class InteractionServiceImpl implements InteractionService {
  private final PostLikeMapper postLikeMapper;
  private final CommentLikeMapper commentLikeMapper;
  private final PostShareMapper postShareMapper;

  public InteractionServiceImpl(PostLikeMapper postLikeMapper,
                                CommentLikeMapper commentLikeMapper,
                                PostShareMapper postShareMapper) {
    this.postLikeMapper = postLikeMapper;
    this.commentLikeMapper = commentLikeMapper;
    this.postShareMapper = postShareMapper;
  }

  /**
   * 点赞帖子
   * @param userId 用户 ID
   * @param postId 帖子 ID
   */
  @Override
  public void likePost(Long userId, Long postId) {
    if (postLikeMapper.exists(postId, userId)) {
      throw new BusinessException(ErrorCode.DUPLICATE_LIKE);
    }
    postLikeMapper.insert(postId, userId);
  }

  /**
   * 取消点赞帖子
   * @param userId 用户 ID
   * @param postId 帖子 ID
   */
  @Override
  public void unlikePost(Long userId, Long postId) {
    postLikeMapper.delete(postId, userId);
  }

  @Override
  public void likeComment(Long userId, Long commentId) {
    if (commentLikeMapper.exists(commentId, userId)) {
      throw new BusinessException(ErrorCode.DUPLICATE_LIKE);
    }
    commentLikeMapper.insert(commentId, userId);
  }

  @Override
  public void unlikeComment(Long userId, Long commentId) {
    commentLikeMapper.delete(commentId, userId);
  }

  @Override
  public void sharePost(Long userId, Long postId) {
    if (postShareMapper.exists(postId, userId)) {
      return;
    }
    postShareMapper.insert(postId, userId);
  }
}
