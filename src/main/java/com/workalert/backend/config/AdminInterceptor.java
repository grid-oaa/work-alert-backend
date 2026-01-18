package com.workalert.backend.config;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {
  @Value("${app.admin.token}")
  private String adminToken;

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String token = request.getHeader("X-Admin-Token");
    if (token == null || !token.equals(adminToken)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }
    return true;
  }
}
