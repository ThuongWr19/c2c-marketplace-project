package com.marketplace.common.exception;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.marketplace.common.dto.ErrorResponse;

import jakarta.validation.ConstraintViolationException;

/**
 * Centralized exception handling for REST APIs.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private String currentTraceId() {
        String traceId = MDC.get("traceId");
        return traceId != null ? traceId : "unknown";
    }

    // ===== 400: Validation errors =====

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldValidationError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new ErrorResponse.FieldValidationError(fieldError.getField(),
                        fieldError.getDefaultMessage(), fieldError.getRejectedValue()))
                .toList();

        ErrorResponse error = ErrorResponse.of("VALIDATION_ERROR", "Request validation failed", fieldErrors,
                currentTraceId());

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<ErrorResponse.FieldValidationError> fieldErrors = ex.getConstraintViolations().stream()
                .map(violation -> new ErrorResponse.FieldValidationError(violation.getPropertyPath().toString(),
                        violation.getMessage(), violation.getInvalidValue()))
                .toList();

        ErrorResponse error = ErrorResponse.of("VALIDATION_ERROR", "Request validation failed", fieldErrors,
                currentTraceId());

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) {
        ErrorResponse error = ErrorResponse.of("MISSING_PARAMETER",
                "Missing required parameter" + ex.getParameterName(), currentTraceId());

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handUnreadableMessage(HttpMessageNotReadableException ex) {
        ErrorResponse error = ErrorResponse.of("MALFORMED_REQUEST", "Request body is malformed or invalid JSON",
                currentTraceId());

        return ResponseEntity.badRequest().body(error);
    }

    // ===== 401 / 403 =====

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        ErrorResponse error = ErrorResponse.of("UNAUTHENTICATED", "Authentication required", currentTraceId());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        ErrorResponse error = ErrorResponse.of("FORBIDDEN", "You do not have permission to perform this action",
                currentTraceId());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    // ===== 404 =====

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = ErrorResponse.of(ex.getErrorCode(), ex.getMessage(), currentTraceId());

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        ErrorResponse error = ErrorResponse.of("NOT_FOUND", "The requested resource was not found", currentTraceId());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // ===== 405 =====

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        ErrorResponse error = ErrorResponse.of("METHOD_NOT_ALLOWED", ex.getMessage(), currentTraceId());

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error);
    }

    // ===== 409 / Business errors =====

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        ErrorResponse error = ErrorResponse.of(ex.getErrorCode(), ex.getMessage(), currentTraceId());

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        ErrorResponse error = ErrorResponse.of(ex.getErrorCode(), ex.getMessage(), currentTraceId());

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    // ===== 500 =====

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception ex) {
        log.error("Unhandled exception occurred", ex);

        ErrorResponse error = ErrorResponse.of("INTERNAL_ERROR", "An unexpected error occurred", currentTraceId());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
