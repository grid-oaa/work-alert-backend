package com.workalert.backend.mapper;

import com.workalert.backend.domain.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PostMapper {
  int insert(Post post);

  Post selectById(@Param("id") Long id);

  List<Post> listApproved(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("size") int size);

  long countApproved(@Param("keyword") String keyword);

  List<Post> listByStatus(@Param("status") Integer status,
                          @Param("offset") int offset,
                          @Param("size") int size);

  long countByStatus(@Param("status") Integer status);

  int updateStatus(@Param("id") Long id, @Param("status") int status, @Param("reason") String reason);

  List<Post> selectMyPosts(@Param("userId")Long userId, @Param("keyword")String keyword,
                           @Param("status")Integer status, @Param("offset")int offset, @Param("size")int size);

  long countMyPosts(@Param("userId")Long userId, @Param("keyword")String keyword,
                    @Param("status")Integer status, @Param("offset")int offset, @Param("size")int size);

  Post selectMyPost(@Param("id") Long id, @Param("userId") Long userId);

  int deleteById(@Param("id") Long id);

  int update(Post post);
}
