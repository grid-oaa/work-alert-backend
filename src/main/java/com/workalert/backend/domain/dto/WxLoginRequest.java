package com.workalert.backend.domain.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求
 */
public class WxLoginRequest {

  /**
   * 微信登录code
   */
  @NotBlank
  private String code;

  /**
   * 昵称
   */
  private String nickname;

  /**
   * 头像地址
   */
  private String avatarUrl;

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getNickname() {
    return nickname;
  }

  public void setNickname(String nickname) {
    this.nickname = nickname;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
  }
}
