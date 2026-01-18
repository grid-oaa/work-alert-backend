package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.domain.dto.EvidenceUploadResponse;
import com.workalert.backend.service.FileService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口
 */
@RestController
@RequestMapping("/api/v1/files")
public class FileController {
  private final FileService fileService;

  public FileController(FileService fileService) {
    this.fileService = fileService;
  }

  /**
   * 上传图片
   * @param file 图片文件
   * @return 图片上传响应
   */
  @PostMapping("/evidence")
  public ApiResponse<EvidenceUploadResponse> upload(@RequestParam("file") MultipartFile file) {
    return ApiResponse.ok(fileService.uploadEvidence(file));
  }
}
