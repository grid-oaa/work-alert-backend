package com.workalert.backend.mapper;

import com.workalert.backend.domain.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {
  int insert(Comment comment);

  Comment selectById(@Param("id") Long id);

  List<Comment> listApprovedByPostId(@Param("postId") Long postId);

  int countByPostId(@Param("postId") Long postId);

  List<Comment> listByStatus(@Param("status") Integer status,
                             @Param("offset") int offset,
                             @Param("size") int size);

  long countByStatus(@Param("status") Integer status);

  int updateStatus(@Param("id") Long id, @Param("status") int status, @Param("reason") String reason);

  int deleteByPostId(@Param("postId") Long postId);
}
