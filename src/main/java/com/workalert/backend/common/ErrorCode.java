package com.workalert.backend.common;

public enum ErrorCode {
  // 统一错误码，便于前后端对齐提示语
  PARAM_ERROR(4001, "参数错误"),
  NICKNAME_PARAM_ERROR(4002, "昵称最多20个字符"),
  UNAUTHORIZED(4010, "未登录"),
  FORBIDDEN(4030, "无权限"),
  NOT_FOUND(4040, "数据不存在"),
  DUPLICATE_LIKE(4091, "已点赞"),
  DUPLICATE_SHARE(4092, "已分享"),
  TOO_MANY_IMAGES(4130, "图片最多上传5张"),
  NOT_APPROVED(4230, "内容未通过审核"),
  SERVER_ERROR(5000, "服务器错误");

  private final int code;
  private final String message;

  ErrorCode(int code, String message) {
    this.code = code;
    this.message = message;
  }

  public int getCode() {
    return code;
  }

  public String getMessage() {
    return message;
  }
}
