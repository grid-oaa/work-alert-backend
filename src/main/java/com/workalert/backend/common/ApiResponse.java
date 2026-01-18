package com.workalert.backend.common;

public class ApiResponse<T> {
  private int code;
  private String message;
  private T data;
  private String traceId;

  public static <T> ApiResponse<T> ok(T data) {
    ApiResponse<T> resp = new ApiResponse<>();
    resp.code = 0;
    resp.message = "ok";
    resp.data = data;
    return resp;
  }

  public static <T> ApiResponse<T> fail(ErrorCode code) {
    ApiResponse<T> resp = new ApiResponse<>();
    resp.code = code.getCode();
    resp.message = code.getMessage();
    return resp;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public T getData() {
    return data;
  }

  public void setData(T data) {
    this.data = data;
  }

  public String getTraceId() {
    return traceId;
  }

  public void setTraceId(String traceId) {
    this.traceId = traceId;
  }
}
