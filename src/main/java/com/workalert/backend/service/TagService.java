package com.workalert.backend.service;

import com.workalert.backend.domain.dto.TagResponse;
import java.util.List;

public interface TagService {
  List<TagResponse> listActiveTags();
}
