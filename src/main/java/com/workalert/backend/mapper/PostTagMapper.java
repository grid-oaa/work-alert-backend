package com.workalert.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PostTagMapper {
  int insertBatch(@Param("postId") Long postId, @Param("tagIds") List<Long> tagIds);

  List<String> listTagNamesByPostId(@Param("postId") Long postId);

  int deleteByPostId(@Param("postId") Long postId);
}
