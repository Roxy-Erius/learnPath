package com.example.common.api;

public interface IErrorCode {

    /**
     *编码 -1 错误 200 成功
     *
     *
     * @return 编码
     */
    Integer GetCode();

    /**
     *错误描述
     *
     * @return 错误描述
     */
    String GetMessage();
}
