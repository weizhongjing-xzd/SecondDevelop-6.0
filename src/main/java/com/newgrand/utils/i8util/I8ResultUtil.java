package com.newgrand.utils.i8util;


import com.newgrand.domain.model.I8ReturnModel;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/8/11 16:42
 */
public class I8ResultUtil {

    public I8ResultUtil() {
    }

    public static I8ReturnModel success() {
        return success("调用成功");
    }

    public static I8ReturnModel success(String message) {
        return success(message, "");
    }

    public static <T> I8Result<T> success(String message, T data) {
        I8Result<T> dateResult = new I8Result();
        dateResult.setCode("0");
        dateResult.setIsOk(true);
        dateResult.setErrorCode("S");
        dateResult.setMessage(message);
        return dateResult;
    }

    public static I8ReturnModel error() {
        return error("调用失败");
    }

    public static I8ReturnModel error(String message) {
        return error(message, "");
    }

    public static <T> I8Result<T> error(String message, T data) {
        I8Result<T> dateResult = new I8Result();
        dateResult.setCode("1");
        dateResult.setIsOk(false);
        dateResult.setErrorCode("E");
        dateResult.setMessage(message);
        dateResult.setData(data);
        return dateResult;
    }
}
