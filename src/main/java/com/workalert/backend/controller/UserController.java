package com.workalert.backend.controller;

import com.workalert.backend.common.ApiResponse;
import com.workalert.backend.common.UserContext;
import com.workalert.backend.domain.dto.UserResponse;
import com.workalert.backend.domain.dto.UserStatsResponse;
import com.workalert.backend.domain.dto.UserUpdateRequest;
import com.workalert.backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  /**
   * 获取当前登录用户信息
   * @return
   */
  @GetMapping("/me")
  public ApiResponse<UserResponse> me() {
    Long userId = UserContext.getUserId();
    return ApiResponse.ok(userService.getCurrentUser(userId));
  }

  /**
   * 获取当前登录用户统计信息
   * @return 统计信息
   */
  @GetMapping("/me/stats")
  public ApiResponse<UserStatsResponse> stats() {
    Long userId = UserContext.getUserId();
    return ApiResponse.ok(userService.getUserStats(userId));
  }

  /**
   * 更新当前登录用户信息
   * @param request 用户信息
   * @return 更新后的用户信息
   */
  @PutMapping("/me")
  public ApiResponse<UserResponse> updateProfile(@RequestBody UserUpdateRequest request) {
    Long userId = UserContext.getUserId();
    return ApiResponse.ok(userService.updateProfile(userId, request));
  }
}
