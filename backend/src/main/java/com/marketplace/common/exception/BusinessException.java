package com.marketplace.common.exception;

/**
 * Thrown when a business rule is violated. Maps to HTTP 409 Conflict by
 * default.
 */
public class BusinessException extends ApiException {

    public BusinessException(String message) {
        super("BUSINESS_ERROR", message);
    }

    public BusinessException(String errorCode, String message) {
        super(errorCode, message);
    }

    @Override
    public int getHttpStatus() {
        return 409;
    }
}
