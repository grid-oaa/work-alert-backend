package com.workalert.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostLikeMapper {
  int insert(@Param("postId") Long postId, @Param("userId") Long userId);

  int delete(@Param("postId") Long postId, @Param("userId") Long userId);

  int countByPostId(@Param("postId") Long postId);

  boolean exists(@Param("postId") Long postId, @Param("userId") Long userId);

  int deleteByPostId(@Param("postId") Long postId);
}
