package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.UserContext;
import com.workalert.backend.domain.dto.LoginResponse;
import com.workalert.backend.domain.dto.WxLoginRequest;
import com.workalert.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }


  /****
   * 微信登录
   * @param request 微信登录请求
   * @return 登录响应
   */
  @PostMapping("/wx-login")
  public ApiResponse<LoginResponse> wxLogin(@Valid @RequestBody WxLoginRequest request) {
    LoginResponse response = authService.loginByWeChat(request.getCode(), request.getNickname(), request.getAvatarUrl());
    return ApiResponse.ok(response);
  }

  /**
   * 退出登录（注销账号）
   * @return 结果
   */
  @PostMapping("/logout")
  public ApiResponse<Void> logout() {
    authService.logout(UserContext.getUserId());
    return ApiResponse.ok(null);
  }
}
