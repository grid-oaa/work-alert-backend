package com.workalert.backend.mapper;

import com.workalert.backend.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
  User selectByOpenid(@Param("openid") String openid);

  User selectById(@Param("id") Long id);

  int insert(User user);

  int updateProfile(User user);

  int deleteById(@Param("id") Long id);
}
