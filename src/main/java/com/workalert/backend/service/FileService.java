package com.workalert.backend.service;

import com.workalert.backend.domain.dto.EvidenceUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
  EvidenceUploadResponse uploadEvidence(MultipartFile file);
}
