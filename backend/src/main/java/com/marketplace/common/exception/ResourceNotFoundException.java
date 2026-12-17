package com.marketplace.common.exception;

/**
 * Thrown when a requested resource does not exist. Maps to HTTP 404.
 */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource, Object indentifier) {
        super("NOT_FOUND", resource + " not found with identifier: " + indentifier);
    }

    public ResourceNotFoundException(String message) {
        super("NOT_FOUND", message);
    }

    @Override
    public int getHttpStatus() {
        return 404;
    }

}
