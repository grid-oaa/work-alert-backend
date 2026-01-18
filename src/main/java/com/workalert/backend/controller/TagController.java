package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.domain.dto.TagResponse;
import com.workalert.backend.service.TagService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {
  private final TagService tagService;

  public TagController(TagService tagService) {
    this.tagService = tagService;
  }

  /**
   * 帖子标签列表
   * @return 帖子标签列表
   */
  @GetMapping
  public ApiResponse<List<TagResponse>> list() {
    return ApiResponse.ok(tagService.listActiveTags());
  }
}
