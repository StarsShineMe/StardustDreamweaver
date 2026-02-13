package com.stardust.common.exception;

/**
 * 自定义业务异常
 */
public class StardustException extends RuntimeException {

    private int code = 500;

    public StardustException(String message) {
        super(message);
    }

    public StardustException(int code, String message) {
        super(message);
        this.code = code;
    }

    public StardustException(String message, Throwable cause) {
        super(message, cause);
    }

    public int getCode() {
        return code;
    }
}
