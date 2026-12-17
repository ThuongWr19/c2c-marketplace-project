package com.marketplace.common.exception;

/**
 * Base exception for application-specific exceptions.
 */
public abstract class ApiException extends RuntimeException {

    private final String errorCode;

    protected ApiException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected ApiException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public abstract int getHttpStatus();
}
