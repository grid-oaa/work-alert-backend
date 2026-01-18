package com.workalert.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommentLikeMapper {
  int insert(@Param("commentId") Long commentId, @Param("userId") Long userId);

  int delete(@Param("commentId") Long commentId, @Param("userId") Long userId);

  int countByCommentId(@Param("commentId") Long commentId);

  boolean exists(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
