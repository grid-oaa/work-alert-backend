package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.UserContext;
import com.workalert.backend.domain.dto.CommentCreateRequest;
import com.workalert.backend.domain.dto.CommentResponse;
import com.workalert.backend.service.CommentService;
import com.workalert.backend.service.InteractionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CommentController {
  private final CommentService commentService;
  private final InteractionService interactionService;

  public CommentController(CommentService commentService, InteractionService interactionService) {
    this.commentService = commentService;
    this.interactionService = interactionService;
  }

  @GetMapping("/posts/{postId}/comments")
  public ApiResponse<List<CommentResponse>> list(@PathVariable("postId") Long postId) {
    return ApiResponse.ok(commentService.listComments(postId));
  }

  @PostMapping("/posts/{postId}/comments")
  public ApiResponse<Long> create(@PathVariable("postId") Long postId, @Valid @RequestBody CommentCreateRequest request) {
    Long userId = UserContext.getUserId();
    return ApiResponse.ok(commentService.createComment(userId, postId, request));
  }

  @PostMapping("/comments/{id}/likes")
  public ApiResponse<Void> like(@PathVariable("id") Long id) {
    interactionService.likeComment(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/comments/{id}/likes")
  public ApiResponse<Void> unlike(@PathVariable("id") Long id) {
    interactionService.unlikeComment(UserContext.getUserId(), id);
    return ApiResponse.ok(null);
  }
}
