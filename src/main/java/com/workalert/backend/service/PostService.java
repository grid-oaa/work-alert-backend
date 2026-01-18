package com.workalert.backend.service;

import com.workalert.backend.common.PageResult;
import com.workalert.backend.domain.dto.AdminPostListItem;
import com.workalert.backend.domain.dto.PostCreateRequest;
import com.workalert.backend.domain.dto.PostDetailResponse;
import com.workalert.backend.domain.dto.PostListItem;
import com.workalert.backend.domain.dto.PostUpdateRequest;

public interface PostService {
  Long createPost(Long userId, PostCreateRequest request);

  PageResult<PostListItem> listPosts(String keyword, int page, int size);

  PostDetailResponse getPostDetail(Long postId);

  PageResult<AdminPostListItem> listPostsByStatus(Integer status, int page, int size);

  PageResult<PostListItem> myPosts(String keyword, int page, int size, Integer status);

  PostDetailResponse getMyPostDetail(Long postId);

  void deletePost(Long userId, Long postId);

  void updatePost(Long userId, Long postId, PostUpdateRequest request);
}
