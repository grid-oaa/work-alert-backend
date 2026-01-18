package com.workalert.backend.mapper;

import com.workalert.backend.domain.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TagMapper {
  List<Tag> listActive();
}
