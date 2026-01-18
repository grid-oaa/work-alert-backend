package com.workalert.backend.service.impl;

import com.workalert.backend.mapper.CommentMapper;
import com.workalert.backend.mapper.PostMapper;
import com.workalert.backend.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditServiceImpl implements AuditService {
  private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);
  private final PostMapper postMapper;
  private final CommentMapper commentMapper;

  public AuditServiceImpl(PostMapper postMapper, CommentMapper commentMapper) {
    this.postMapper = postMapper;
    this.commentMapper = commentMapper;
  }

  @Override
  public void auditPost(Long postId, int status, String reason) {
    postMapper.updateStatus(postId, status, reason);
    log.info("审核帖子完成 postId={} status={} reason={}", postId, status, reason);
  }

  @Override
  public void auditComment(Long commentId, int status, String reason) {
    commentMapper.updateStatus(commentId, status, reason);
    log.info("审核评论完成 commentId={} status={} reason={}", commentId, status, reason);
  }
}
