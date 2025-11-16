package com.example.common.api;


import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.Optional;

@Data
@NoArgsConstructor
public class ApiResult<T> implements Serializable {

    // Java 序列化的 “版本身份证”，保证对象序列化 / 反序列化的兼容性；
    private static final long serialVersionUID = -4153430394359594346L;
    // 程序的 “运行记录仪”，帮助开发者观察、调试、排查程序行为。
    private static final Logger logger = LoggerFactory.getLogger(ApiResult.class);

    /**
     * 业务状态码
     */
    private long code;

    /**
     * 结果集
     */
    private T data;

    /**
     * 接口描述
     */
    private String message;

    /**
     * 全参
     *
     * @param code
     * @param message
     * @param data
     */
    public ApiResult(long code,String message,T data){
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public ApiResult(IErrorCode errorCode){
        errorCode = Optional.ofNullable(errorCode).orElse(ApiErrorCode.FAILED);
        this.code = errorCode.GetCode();
        this.message = errorCode.GetMessage();
    }

    public static <T> ApiResult<T> success(){
        return new ApiResult<T>(ApiErrorCode.SUCCESS.GetCode(),ApiErrorCode.SUCCESS.GetMessage(),null);
    }

    public static <T> ApiResult<T> success(T data){
        return new ApiResult<T>(ApiErrorCode.SUCCESS.GetCode(),ApiErrorCode.SUCCESS.GetMessage(),data);
    }

    public static <T> ApiResult<T> success(String message,T data){
        return new ApiResult<T>(ApiErrorCode.SUCCESS.GetCode(),message,data);
    }

    public static <T> ApiResult<T> failed(){return failed(ApiErrorCode.FAILED);}

    public static <T> ApiResult<T> failed(IErrorCode errorCode){
        logger.error("API 请求失败：错误码{},错误信息{} ",errorCode.GetCode(),errorCode.GetMessage());
        return new ApiResult<T>(errorCode.GetCode(),errorCode.GetMessage(),null);
    }

    public static <T> ApiResult<T> failed(String message){
        logger.error("API 请求失败：错误信息{}",message);
        return new ApiResult<T>(ApiErrorCode.FAILED.GetCode(),message,null);
    }

    public static <T> ApiResult<T> failed(IErrorCode errorCode,String message){
        logger.error("API 请求失败：错误码{},错误信息{}",errorCode.GetCode(),message);
        return new ApiResult<T>(errorCode.GetCode(),message,null);
    }
}
