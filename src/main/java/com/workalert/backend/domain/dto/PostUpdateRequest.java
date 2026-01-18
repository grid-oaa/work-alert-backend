package com.workalert.backend.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 帖子更新请求
 */
public class PostUpdateRequest {
  /**
   * 公司名称
   */
  @NotBlank
  private String companyName;

  /**
   * 帖子标题
   */
  @NotBlank
  private String title;

  /**
   * 帖子内容
   */
  @NotBlank
  private String content;

  /**
   * 标签 id 列表
   */
  private List<Long> tagIds;

  /**
   * 图片 id 列表
   */
  @Size(max = 5)
  private List<Long> evidenceIds;

  /**
   * 是否匿名
   */
  @NotNull
  private Boolean anonymous;

  public String getCompanyName() {
    return companyName;
  }

  public void setCompanyName(String companyName) {
    this.companyName = companyName;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public List<Long> getTagIds() {
    return tagIds;
  }

  public void setTagIds(List<Long> tagIds) {
    this.tagIds = tagIds;
  }

  public List<Long> getEvidenceIds() {
    return evidenceIds;
  }

  public void setEvidenceIds(List<Long> evidenceIds) {
    this.evidenceIds = evidenceIds;
  }

  public Boolean getAnonymous() {
    return anonymous;
  }

  public void setAnonymous(Boolean anonymous) {
    this.anonymous = anonymous;
  }
}
