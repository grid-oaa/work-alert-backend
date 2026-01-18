package com.workalert.backend.service;

import com.workalert.backend.domain.dto.CommentCreateRequest;
import com.workalert.backend.domain.dto.CommentResponse;
import com.workalert.backend.common.PageResult;
import com.workalert.backend.domain.dto.AdminCommentListItem;
import java.util.List;

public interface CommentService {
  Long createComment(Long userId, Long postId, CommentCreateRequest request);

  List<CommentResponse> listComments(Long postId);

  PageResult<AdminCommentListItem> listCommentsByStatus(Integer status, int page, int size);
}
