package com.workalert.backend.domain.dto;

public class EvidenceUploadResponse {
  private Long evidenceId;
  private String url;

  public EvidenceUploadResponse(Long evidenceId, String url) {
    this.evidenceId = evidenceId;
    this.url = url;
  }

  public Long getEvidenceId() {
    return evidenceId;
  }

  public String getUrl() {
    return url;
  }
}
