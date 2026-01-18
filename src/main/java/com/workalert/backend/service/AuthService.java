package com.workalert.backend.service;

import com.workalert.backend.domain.dto.LoginResponse;

public interface AuthService {
  LoginResponse loginByWeChat(String code, String nickname, String avatarUrl);

  void logout(Long userId);
}
