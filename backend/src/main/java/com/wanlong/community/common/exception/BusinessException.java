package com.wanlong.community.common.exception;

import lombok.Data;

/**
 * 自定义业务异常
 * 
 * @author Wanlong Community
 */
@Data
public class BusinessException extends RuntimeException {

    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
