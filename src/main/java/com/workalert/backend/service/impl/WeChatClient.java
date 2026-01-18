package com.workalert.backend.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * 微信客户端
 */
@Component
public class WeChatClient {
  private final RestTemplate restTemplate;

  @Value("${app.wx.appid}")
  private String appId;

  @Value("${app.wx.secret}")
  private String secret;

  @Value("${app.wx.jscode2session-url}")
  private String jscode2sessionUrl;

  public WeChatClient(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  /**
   * 调用微信接口获取用户的 openid
   * @param code 微信登录 code
   * @return 用户的 openid
   */
  public String fetchOpenId(String code) {
    // 优化：使用 String.format 构建 URL，提高可读性
    String url = String.format(
        "%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
        jscode2sessionUrl, appId, secret, code
    );
    String response = restTemplate.getForObject(url, String.class);
    // 检查微信接口返回是否为空
    if (response == null || response.trim().isEmpty()) {
      // 如果为空，抛出未授权业务异常
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonNode node = mapper.readTree(response);
      JsonNode openidNode = node.get("openid");
      // 检查返回的 JSON 中是否存在openid字段或其值是否为空
      if (openidNode == null || openidNode.asText().trim().isEmpty()) {
        // 如果openid不存在或为空，抛出未授权业务异常
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
      }
      // 返回获取到的 openid
      return openidNode.asText();
    } catch (IOException e) {
      // 如果在解析JSON过程中发生IO异常，抛出服务器错误业务异常
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }
  }
}
