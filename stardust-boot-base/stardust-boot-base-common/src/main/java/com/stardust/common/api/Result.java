package com.stardust.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果
 */
@Data
public class Result<T> implements Serializable {

    private boolean success;
    private int code;
    private String message;
    private T result;
    private long timestamp = System.currentTimeMillis();

    public static <T> Result<T> ok() {
        Result<T> r = new Result<>();
        r.setSuccess(true);
        r.setCode(200);
        r.setMessage("操作成功");
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = ok();
        r.setResult(data);
        return r;
    }

    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = ok();
        r.setMessage(message);
        r.setResult(data);
        return r;
    }

    public static <T> Result<T> error(String message) {
        Result<T> r = new Result<>();
        r.setSuccess(false);
        r.setCode(500);
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.setSuccess(false);
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> noauth(String message) {
        return error(401, message);
    }

    public static <T> Result<T> nopermission(String message) {
        return error(403, message);
    }
}
