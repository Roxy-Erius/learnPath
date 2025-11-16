package com.example.common.api;

public enum ApiErrorCode implements IErrorCode{

    SUCCESS(200,"操作成功"),

    FAILED(-1,"操作失败")
    ;
    private final Integer code;
    private final String message;

    ApiErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer GetCode() {
        return code;
    }

    @Override
    public String GetMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "ApiErrorCode{" +
                "code=" + code +
                ", message='" + message + '\'' +
                '}';
    }
}
