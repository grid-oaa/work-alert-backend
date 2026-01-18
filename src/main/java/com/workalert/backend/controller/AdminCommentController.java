package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.common.PageResult;
import com.workalert.backend.domain.dto.AdminCommentListItem;
import com.workalert.backend.domain.dto.AuditRequest;
import com.workalert.backend.domain.enums.AuditStatus;
import com.workalert.backend.service.AuditService;
import com.workalert.backend.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/comments")
public class AdminCommentController {
  private final CommentService commentService;
  private final AuditService auditService;

  public AdminCommentController(CommentService commentService, AuditService auditService) {
    this.commentService = commentService;
    this.auditService = auditService;
  }

  @GetMapping
  public ApiResponse<PageResult<AdminCommentListItem>> list(@RequestParam(name = "status", required = false) Integer status,
                                                            @RequestParam(name = "page", defaultValue = "1") int page,
                                                            @RequestParam(name = "size", defaultValue = "10") int size) {
    return ApiResponse.ok(commentService.listCommentsByStatus(status, page, size));
  }

  @PutMapping("/{id}/audit")
  public ApiResponse<Void> audit(@PathVariable("id") Long id, @Valid @RequestBody AuditRequest request) {
    validateAuditRequest(request);
    auditService.auditComment(id, request.getStatus(), request.getReason());
    return ApiResponse.ok(null);
  }

  private void validateAuditRequest(AuditRequest request) {
    Integer status = request.getStatus();
    if (status == null) {
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    if (status != AuditStatus.APPROVED.getCode() && status != AuditStatus.REJECTED.getCode()) {
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    if (status == AuditStatus.REJECTED.getCode()) {
      // 驳回必须填写原因
      if (request.getReason() == null || request.getReason().trim().isEmpty()) {
        throw new BusinessException(ErrorCode.PARAM_ERROR);
      }
    }
  }
}
