package com.company.akb.common.web;

import com.company.akb.common.api.ApiResponse;
import com.company.akb.common.error.BizException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BizException.class)
  public ResponseEntity<ApiResponse<Void>> handleBiz(BizException e) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.fail(e.getCode(), e.getMessage()));
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
  public ResponseEntity<ApiResponse<Void>> handleValidation(Exception e) {
    String msg;
    if (e instanceof MethodArgumentNotValidException ex) {
      msg = ex.getBindingResult().getAllErrors().stream()
          .findFirst()
          .map(err -> err.getDefaultMessage())
          .orElse("参数校验失败");
    } else if (e instanceof BindException ex) {
      msg = ex.getBindingResult().getAllErrors().stream()
          .findFirst()
          .map(err -> err.getDefaultMessage())
          .orElse("参数校验失败");
    } else {
      msg = "参数校验失败";
    }
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.fail("VALIDATION_ERROR", msg));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnknown(Exception e, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.fail("INTERNAL_ERROR", "服务器内部错误"));
  }
}

