package com.example.common.exception;

import com.example.common.api.IErrorCode;

public class ApiException extends RuntimeException {
    private IErrorCode errorCode;

    public ApiException(IErrorCode errorCode) {
        super(errorCode.GetMessage());
        this.errorCode = errorCode;
    }

    public IErrorCode getErrorCode() {return errorCode;}

    public ApiException(String message) {super(message);}
}
