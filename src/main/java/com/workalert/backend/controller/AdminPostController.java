package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.common.PageResult;
import com.workalert.backend.domain.dto.AdminPostListItem;
import com.workalert.backend.domain.dto.AuditRequest;
import com.workalert.backend.domain.enums.AuditStatus;
import com.workalert.backend.service.AuditService;
import com.workalert.backend.service.PostService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/posts")
public class AdminPostController {
  private final PostService postService;
  private final AuditService auditService;

  public AdminPostController(PostService postService, AuditService auditService) {
    this.postService = postService;
    this.auditService = auditService;
  }

  @GetMapping
  public ApiResponse<PageResult<AdminPostListItem>> list(@RequestParam(name = "status", required = false) Integer status,
                                                         @RequestParam(name = "page", defaultValue = "1") int page,
                                                         @RequestParam(name = "size", defaultValue = "10") int size) {
    return ApiResponse.ok(postService.listPostsByStatus(status, page, size));
  }

  @PutMapping("/{id}/audit")
  public ApiResponse<Void> audit(@PathVariable("id") Long id, @Valid @RequestBody AuditRequest request) {
    validateAuditRequest(request);
    auditService.auditPost(id, request.getStatus(), request.getReason());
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
