package com.workalert.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StatsMapper {
  long countUserPosts(@Param("userId") Long userId);

  long countUserLikes(@Param("userId") Long userId);

  long countUserComments(@Param("userId") Long userId);
}
