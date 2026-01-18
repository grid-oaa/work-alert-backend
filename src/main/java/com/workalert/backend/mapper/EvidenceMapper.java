package com.workalert.backend.mapper;

import com.workalert.backend.domain.entity.Evidence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface EvidenceMapper {
  int insert(Evidence evidence);

  int insertBatch(@Param("postId") Long postId, @Param("evidenceIds") List<Long> evidenceIds);

  List<String> listUrlsByPostId(@Param("postId") Long postId);

  Evidence selectById(@Param("id") Long id);

  int deleteByPostId(@Param("postId") Long postId);
}
