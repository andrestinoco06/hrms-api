package com.manager.people.hrms.shared.exception;

import lombok.Getter;

/**
 * Base exception for all business-related errors.
 * Provides a foundation for domain-specific exceptions with consistent error handling.
 */
@Getter
public abstract class BusinessException extends RuntimeException {
    
    private final ErrorCode errorCode;
    
    protected BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    protected BusinessException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public int getHttpStatus() {
        return errorCode.getHttpStatus();
    }
}
