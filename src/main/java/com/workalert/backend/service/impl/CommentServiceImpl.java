package com.workalert.backend.service.impl;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.common.PageResult;
import com.workalert.backend.domain.dto.AdminCommentListItem;
import com.workalert.backend.domain.dto.CommentCreateRequest;
import com.workalert.backend.domain.dto.CommentResponse;
import com.workalert.backend.domain.entity.Comment;
import com.workalert.backend.domain.entity.User;
import com.workalert.backend.mapper.CommentLikeMapper;
import com.workalert.backend.mapper.CommentMapper;
import com.workalert.backend.mapper.UserMapper;
import com.workalert.backend.service.CommentService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CommentServiceImpl implements CommentService {
  private final CommentMapper commentMapper;
  private final CommentLikeMapper commentLikeMapper;
  private final UserMapper userMapper;

  @Value("${app.page.default-size:10}")
  private int defaultSize;

  public CommentServiceImpl(CommentMapper commentMapper, CommentLikeMapper commentLikeMapper, UserMapper userMapper) {
    this.commentMapper = commentMapper;
    this.commentLikeMapper = commentLikeMapper;
    this.userMapper = userMapper;
  }

  @Override
  public Long createComment(Long userId, Long postId, CommentCreateRequest request) {
    // 回复只能指向顶级评论，避免多级回复
    Long replyId = request.getReplyToCommentId();
    if (replyId != null) {
      Comment parent = commentMapper.selectById(replyId);
      if (parent == null || parent.getParentId() != null) {
        throw new BusinessException(ErrorCode.PARAM_ERROR);
      }
    }
    Comment comment = new Comment();
    comment.setPostId(postId);
    comment.setUserId(userId);
    comment.setParentId(replyId);
    comment.setContent(request.getContent());
    comment.setStatus(1);
    commentMapper.insert(comment);
    return comment.getId();
  }

  @Override
  public List<CommentResponse> listComments(Long postId) {
    List<Comment> comments = commentMapper.listApprovedByPostId(postId);
    return comments.stream().map(comment -> {
      CommentResponse response = new CommentResponse();
      response.setId(comment.getId());
      response.setPostId(comment.getPostId());
      response.setUserId(comment.getUserId());
      response.setParentId(comment.getParentId());
      response.setContent(comment.getContent());
      response.setCreatedAt(comment.getCreatedAt());
      response.setLikeCount(commentLikeMapper.countByCommentId(comment.getId()));
      User user = userMapper.selectById(comment.getUserId());
      if (user != null) {
        response.setAuthorName(user.getNickname());
        response.setAuthorAvatar(user.getAvatarUrl());
      }
      return response;
    }).collect(Collectors.toList());
  }

  @Override
  public PageResult<AdminCommentListItem> listCommentsByStatus(Integer status, int page, int size) {
    int pageSize = size > 0 ? size : defaultSize;
    int pageIndex = Math.max(page, 1);
    int offset = (pageIndex - 1) * pageSize;
    List<Comment> comments = commentMapper.listByStatus(status, offset, pageSize);
    long total = commentMapper.countByStatus(status);

    List<AdminCommentListItem> items = comments.stream().map(comment -> {
      AdminCommentListItem item = new AdminCommentListItem();
      item.setId(comment.getId());
      item.setPostId(comment.getPostId());
      item.setUserId(comment.getUserId());
      item.setParentId(comment.getParentId());
      item.setContent(comment.getContent());
      item.setStatus(comment.getStatus());
      item.setRejectReason(comment.getRejectReason());
      item.setCreatedAt(comment.getCreatedAt());
      User user = userMapper.selectById(comment.getUserId());
      if (user != null) {
        item.setAuthorName(user.getNickname());
        item.setAuthorAvatar(user.getAvatarUrl());
      }
      return item;
    }).collect(Collectors.toList());

    return new PageResult<>(items, pageIndex, pageSize, total);
  }
}
