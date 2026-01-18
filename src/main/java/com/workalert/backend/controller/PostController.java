package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.PageResult;
import com.workalert.backend.common.UserContext;
import com.workalert.backend.domain.dto.PostCreateRequest;
import com.workalert.backend.domain.dto.PostDetailResponse;
import com.workalert.backend.domain.dto.PostListItem;
import com.workalert.backend.domain.dto.PostUpdateRequest;
import com.workalert.backend.service.InteractionService;
import com.workalert.backend.service.PostService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {
  private final PostService postService;
  private final InteractionService interactionService;

  public PostController(PostService postService, InteractionService interactionService) {
    this.postService = postService;
    this.interactionService = interactionService;
  }

  /**
   * 获取帖子列表
   * @param keyword 关键字
   * @param page 页码
   * @param size 每页大小
   * @return 帖子列表
   */
  @GetMapping
  public ApiResponse<PageResult<PostListItem>> list(@RequestParam(name = "keyword", required = false) String keyword,
                                                    @RequestParam(name = "page", defaultValue = "1") int page,
                                                    @RequestParam(name = "size", defaultValue = "10") int size) {
    return ApiResponse.ok(postService.listPosts(keyword, page, size));
  }

  /**
   * 创建帖子
   * @param request 帖子创建请求
   * @return 帖子 ID
   */
  @PostMapping
  public ApiResponse<Long> create(@Valid @RequestBody PostCreateRequest request) {
    Long userId = UserContext.getUserId();
    return ApiResponse.ok(postService.createPost(userId, request));
  }

  /**
   * 获取帖子详情
   * @param id 帖子 ID
   * @return 帖子详情
   */
  @GetMapping("/{id}")
  public ApiResponse<PostDetailResponse> detail(@PathVariable("id") Long id) {
    return ApiResponse.ok(postService.getPostDetail(id));
  }

  /**
   * 点赞
   * @param id 帖子 ID
   * @return 点赞结果
   */
  @PostMapping("/{id}/likes")
  public ApiResponse<Void> like(@PathVariable("id") Long id) {
    interactionService.likePost(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }

  /**
   * 取消点赞
   * @param id 帖子 ID
   * @return 取消点赞结果
   */
  @DeleteMapping("/{id}/likes")
  public ApiResponse<Void> unlike(@PathVariable("id") Long id) {
    interactionService.unlikePost(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/shares")
  public ApiResponse<Void> share(@PathVariable("id") Long id) {
    interactionService.sharePost(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }

  /**
   * 我的发布记录
   */
  @GetMapping("/myPosts")
  public ApiResponse<PageResult<PostListItem>> myPosts(@RequestParam(name = "keyword", required = false) String keyword,
                                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                                 @RequestParam(name = "size", defaultValue = "10") int size,
                                                 @RequestParam(name = "status", required = false) Integer status) {
    return ApiResponse.ok(postService.myPosts(keyword, page, size, status));
  }

  /**
   * 获取我的帖子详情
   * @param id 帖子 ID
   * @return 帖子详情
   */
  @GetMapping("/getMyPostDetail")
  public ApiResponse<PostDetailResponse> getMyPostDetail(@RequestParam("id") Long id){
    return ApiResponse.ok(postService.getMyPostDetail(id));
  }

  /**
   * 删除我的帖子
   * @param id 帖子 ID
   * @return 结果
   */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteMyPost(@PathVariable("id") Long id) {
    postService.deletePost(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }

  /**
   * 编辑我的帖子
   * @param id 帖子 ID
   * @param request 更新请求
   * @return 结果
   */
  @PutMapping("/{id}")
  public ApiResponse<Void> updateMyPost(@PathVariable("id") Long id, @Valid @RequestBody PostUpdateRequest request) {
    postService.updatePost(UserContext.getUserId(), id, request);
    return ApiResponse.ok(null);
  }
}
