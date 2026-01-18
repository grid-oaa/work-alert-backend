package com.workalert.backend.service;

public interface AuditService {
  void auditPost(Long postId, int status, String reason);

  void auditComment(Long commentId, int status, String reason);
}
