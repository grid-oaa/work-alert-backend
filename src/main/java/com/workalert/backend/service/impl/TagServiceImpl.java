package com.workalert.backend.service.impl;

import com.workalert.backend.domain.dto.TagResponse;
import com.workalert.backend.domain.entity.Tag;
import com.workalert.backend.mapper.TagMapper;
import com.workalert.backend.service.TagService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl implements TagService {
  private final TagMapper tagMapper;

  public TagServiceImpl(TagMapper tagMapper) {
    this.tagMapper = tagMapper;
  }

  @Override
  public List<TagResponse> listActiveTags() {
    List<Tag> tags = tagMapper.listActive();
    return tags.stream()
      .map(tag -> new TagResponse(tag.getId(), tag.getName()))
      .collect(Collectors.toList());
  }
}
