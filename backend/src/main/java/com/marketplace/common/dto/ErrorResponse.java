package com.marketplace.common.dto;

import java.time.Instant;
import java.util.List;

/**
 * Standard error envelope for all API errors.
 */
public record ErrorResponse(String code, String message, List<FieldValidationError> FieldErrors, String traceId,
        Instant timeStamp) {

    public record FieldValidationError(String field, String messsage, Object rejectValue) {
    }

    public static ErrorResponse of(String code, String message, String traceId) {
        return new ErrorResponse(code, message, List.of(), traceId, Instant.now());
    }

    public static ErrorResponse of(String code, String message, List<FieldValidationError> fieldErrors,
            String traceId) {
        return new ErrorResponse(code, message, fieldErrors, traceId, Instant.now());
    }
}
