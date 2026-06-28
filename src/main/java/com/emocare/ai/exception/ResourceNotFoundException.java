package com.emocare.ai.exception;

import com.emocare.ai.enums.ErrorCode;

/**
 * 资源未找到异常
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object id) {
        super(ErrorCode.DATA_NOT_FOUND, String.format("%s不存在，id: %s", resource, id));
    }

    public ResourceNotFoundException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }
}