package com.workalert.backend.domain.dto;

public class UserStatsResponse {
  private long postCount;
  private long likeCount;
  private long commentCount;

  public UserStatsResponse(long postCount, long likeCount, long commentCount) {
    this.postCount = postCount;
    this.likeCount = likeCount;
    this.commentCount = commentCount;
  }

  public long getPostCount() {
    return postCount;
  }

  public long getLikeCount() {
    return likeCount;
  }

  public long getCommentCount() {
    return commentCount;
  }
}
