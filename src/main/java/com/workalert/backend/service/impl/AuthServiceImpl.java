package com.workalert.backend.service.impl;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.common.JwtUtil;
import com.workalert.backend.common.UserConstants;
import com.workalert.backend.domain.dto.LoginResponse;
import com.workalert.backend.domain.dto.UserResponse;
import com.workalert.backend.domain.entity.User;
import com.workalert.backend.mapper.UserMapper;
import com.workalert.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
  private final UserMapper userMapper;
  private final WeChatClient weChatClient;

  @Value("${app.jwt.secret}")
  private String secret;

  @Value("${app.jwt.expire-hours}")
  private long expireHours;

  public AuthServiceImpl(UserMapper userMapper, WeChatClient weChatClient) {
    this.userMapper = userMapper;
    this.weChatClient = weChatClient;
  }

  /**
   * 微信登录
   * 1. 调用微信接口获取用户的 openid
   * 2. 根据 openid 查询用户是否存在
   * 3. 如果用户不存在，则创建新用户
   * 4. 如果用户已存在，则更新用户的昵称和头像信息
   * 5. 计算 JWT token 的一周过期时间（毫秒）
   * 6. 生成 JWT token
   * 7. 构建用户响应对象
   *
   * @param code 微信登录 code
   * @param nickname 微信昵称
   * @param avatarUrl 微信头像地址
   * @return 登录响应
   */
  @Override
  public LoginResponse loginByWeChat(String code, String nickname, String avatarUrl) {
    // 昵称最多20个字符
    if (nickname.length() > 20) {
      throw new BusinessException(ErrorCode.NICKNAME_PARAM_ERROR);
    }
    // 1. 调用微信接口获取用户的 openid
    String openid = weChatClient.fetchOpenId(code);
    // 2. 根据 openid 查询用户是否存在
    User user = userMapper.selectByOpenid(openid);
    if (user == null) {
      // 3. 如果用户不存在，则创建新用户
      user = new User();
      user.setOpenid(openid);
      user.setNickname(nickname);
      user.setAvatarUrl(avatarUrl);
      user.setStatus(UserConstants.STATUS_ENABLE); // 默认状态为启用
      userMapper.insert(user);
    } else {
      // 4. 如果用户已存在，则更新用户的昵称和头像信息
      user.setNickname(nickname);
      user.setAvatarUrl(avatarUrl);
      userMapper.updateProfile(user);
    }
    // 5. 计算 JWT token 的过期时间（毫秒）
    long expireMillis = expireHours * 60 * 60 * 1000;
    // 6. 生成 JWT token
    String token = JwtUtil.generateToken(user.getId(), secret, expireMillis);
    // 7. 构建用户响应对象
    UserResponse userResp = new UserResponse(user.getId(), user.getNickname(), user.getAvatarUrl());
    return new LoginResponse(token, userResp);
  }

  @Override
  @Transactional
  public void logout(Long userId) {
    // 物理删除用户
    userMapper.deleteById(userId);
  }
}
