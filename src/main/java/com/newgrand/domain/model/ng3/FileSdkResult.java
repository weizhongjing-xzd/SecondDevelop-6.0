package com.newgrand.domain.model.ng3;

import lombok.Data;

import java.io.Serializable;

@Data
public class FileSdkResult<T> implements Serializable {

    private Integer code;

    private String message;

    private T data;

    private FileSdkResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> FileSdkResult<T> success(T data) {
        return success("成功", data);
    }

    public static <T> FileSdkResult<T> success(String message, T data) {
        return new FileSdkResult<>(200, message, data);
    }

    public static <T> FileSdkResult<T> failure(String message) {
        return new FileSdkResult<>(500, message, null);
    }

    public static <T> FileSdkResult<T> failure(String message, T data) {
        return new FileSdkResult<>(500, message, data);
    }
}
