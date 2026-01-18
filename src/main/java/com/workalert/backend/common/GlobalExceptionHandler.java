package com.workalert.backend.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BusinessException.class)
  public ApiResponse<Void> handleBusiness(BusinessException ex) {
    log.warn("业务异常 code={} message={}", ex.getErrorCode().getCode(), ex.getMessage());
    return ApiResponse.fail(ex.getErrorCode());
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, HttpMessageNotReadableException.class})
  public ApiResponse<Void> handleValidation(Exception ex) {
    log.warn("参数校验异常 message={}", ex.getMessage());
    return ApiResponse.fail(ErrorCode.PARAM_ERROR);
  }

  @ExceptionHandler(DuplicateKeyException.class)
  public ApiResponse<Void> handleDuplicate(DuplicateKeyException ex) {
    log.warn("唯一键冲突 message={}", ex.getMessage());
    String message = ex.getMessage();
    if (message != null && (message.contains("post_share") || message.contains("uk_post_share"))) {
      return ApiResponse.fail(ErrorCode.DUPLICATE_SHARE);
    }
    return ApiResponse.fail(ErrorCode.DUPLICATE_LIKE);
  }

  @ExceptionHandler(Exception.class)
  public ApiResponse<Void> handleOther(Exception ex) {
    log.error("系统异常", ex);
    return ApiResponse.fail(ErrorCode.SERVER_ERROR);
  }
}
