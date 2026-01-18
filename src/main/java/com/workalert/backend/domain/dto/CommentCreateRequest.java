package com.workalert.backend.domain.dto;

import jakarta.validation.constraints.NotBlank;

public class CommentCreateRequest {
  @NotBlank
  private String content;
  private Long replyToCommentId;

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public Long getReplyToCommentId() {
    return replyToCommentId;
  }

  public void setReplyToCommentId(Long replyToCommentId) {
    this.replyToCommentId = replyToCommentId;
  }
}
