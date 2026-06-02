package com.company.akb.common.api;

public record ApiResponse<T>(
    boolean success,
    String code,
    String message,
    T data
) {
  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, "OK", "OK", data);
  }

  public static <T> ApiResponse<T> ok() {
    return new ApiResponse<>(true, "OK", "OK", null);
  }

  public static <T> ApiResponse<T> fail(String code, String message) {
    return new ApiResponse<>(false, code, message, null);
  }
}

