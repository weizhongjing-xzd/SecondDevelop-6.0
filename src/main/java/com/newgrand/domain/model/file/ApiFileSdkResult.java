package com.newgrand.domain.model.file;

import lombok.Data;

import java.io.Serializable;

@Data
public class ApiFileSdkResult<T> implements Serializable {

    private Integer code;

    private String message;

    private T data;

    private ApiFileSdkResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiFileSdkResult<T> success(T data) {
        return success("成功", data);
    }

    public static <T> ApiFileSdkResult<T> success(String message, T data) {
        return new ApiFileSdkResult<>(200, message, data);
    }

    public static <T> ApiFileSdkResult<T> failure(String message) {
        return new ApiFileSdkResult<>(500, message, null);
    }

    public static <T> ApiFileSdkResult<T> failure(String message, T data) {
        return new ApiFileSdkResult<>(500, message, data);
    }
}
