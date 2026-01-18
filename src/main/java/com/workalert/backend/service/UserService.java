package com.workalert.backend.service;

import com.workalert.backend.domain.dto.UserResponse;
import com.workalert.backend.domain.dto.UserStatsResponse;
import com.workalert.backend.domain.dto.UserUpdateRequest;

public interface UserService {
  UserResponse getCurrentUser(Long userId);

  UserStatsResponse getUserStats(Long userId);

  UserResponse updateProfile(Long userId, UserUpdateRequest request);
}
