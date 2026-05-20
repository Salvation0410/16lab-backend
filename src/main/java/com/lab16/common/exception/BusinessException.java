package com.lab16.common.exception;

import lombok.Getter;

/**
 * 封装业务异常信息的基础异常类型。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}