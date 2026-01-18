package com.workalert.backend.service.impl;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.domain.dto.UserResponse;
import com.workalert.backend.domain.dto.UserStatsResponse;
import com.workalert.backend.domain.dto.UserUpdateRequest;
import com.workalert.backend.domain.entity.User;
import com.workalert.backend.mapper.StatsMapper;
import com.workalert.backend.mapper.UserMapper;
import com.workalert.backend.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
  private final UserMapper userMapper;
  private final StatsMapper statsMapper;

  public UserServiceImpl(UserMapper userMapper, StatsMapper statsMapper) {
    this.userMapper = userMapper;
    this.statsMapper = statsMapper;
  }

  /**
   * 获取当前登录用户信息
   * @param userId 用户 ID
   * @return 用户信息
   */
  @Override
  public UserResponse getCurrentUser(Long userId) {
    User user = userMapper.selectById(userId);
    if (user == null) {
      return null;
    }
    return new UserResponse(user.getId(), user.getNickname(), user.getAvatarUrl());
  }

  /**
   * 获取当前登录用户统计信息
   * @param userId 用户 ID
   * @return 统计信息
   */
  @Override
  public UserStatsResponse getUserStats(Long userId) {
    long postCount = statsMapper.countUserPosts(userId);
    long likeCount = statsMapper.countUserLikes(userId);
    long commentCount = statsMapper.countUserComments(userId);
    return new UserStatsResponse(postCount, likeCount, commentCount);
  }

  /**
   * 更新当前登录用户信息。
   *
   * @param userId 用户 ID
   * @param request 包含用户昵称和头像 URL 的更新请求
   * @return 更新后的用户信息响应对象
   */
  @Override
  public UserResponse updateProfile(Long userId, UserUpdateRequest request) {
    if (request == null) {
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND);
    }
    String nickname = request.getNickname();
    String avatarUrl = request.getAvatarUrl();
    if ((nickname == null || nickname.trim().isEmpty()) && (avatarUrl == null || avatarUrl.trim().isEmpty())) {
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    if (nickname != null && nickname.trim().length() > 20) {
      throw new BusinessException(ErrorCode.NICKNAME_PARAM_ERROR);
    }
    if (nickname != null && !nickname.trim().isEmpty()) {
      user.setNickname(nickname.trim());
    }
    if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
      user.setAvatarUrl(avatarUrl.trim());
    }
    userMapper.updateProfile(user);
    return new UserResponse(user.getId(), user.getNickname(), user.getAvatarUrl());
  }
}
