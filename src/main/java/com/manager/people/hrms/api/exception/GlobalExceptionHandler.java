package com.manager.people.hrms.api.exception;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.manager.people.hrms.shared.exception.BusinessException;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorResponse;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for consistent error responses across the application.
 * 
 * Features:
 * - Standardized error response format
 * - Comprehensive logging with user context
 * - Security-aware error messages
 * - Trace ID for debugging
 * - Different handling for dev vs prod environments
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handles business exceptions from domain layer.
     * Maps domain exceptions to appropriate HTTP status codes.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.warn("Business exception [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ex.getHttpStatus())
            .error(HttpStatus.valueOf(ex.getHttpStatus()).getReasonPhrase())
            .errorCode(ex.getErrorCode().getCode())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
    }
    
    /**
     * Handles validation errors from @Valid annotations.
     * Provides detailed field-level validation messages.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        List<String> details = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(this::formatFieldError)
            .collect(Collectors.toList());
        
        log.debug("Validation errors [{}] for user [{}]: {}", 
            traceId, userContext, details);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(400)
            .error("Bad Request")
            .errorCode("VALIDATION_FAILED")
            .message("Request validation failed")
            .path(request.getRequestURI())
            .details(details)
            .traceId(traceId)
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * Handles malformed JSON requests.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.debug("Malformed JSON request [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(400)
            .error("Bad Request")
            .errorCode("MALFORMED_REQUEST")
            .message("Invalid JSON format in request body")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * Handles type conversion errors in path variables and request parameters.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.debug("Type conversion error [{}] for user [{}]: parameter '{}' with value '{}'", 
            traceId, userContext, ex.getName(), ex.getValue());
        
        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s", 
            ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(400)
            .error("Bad Request")
            .errorCode("INVALID_INPUT")
            .message(message)
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * Handles business rule violation exceptions.
     * Maps to 422 Unprocessable Entity for domain logic violations.
     */
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRuleViolation(
            BusinessRuleViolationException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.warn("Business rule violation [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ex.getHttpStatus())
            .error(HttpStatus.valueOf(ex.getHttpStatus()).getReasonPhrase())
            .errorCode(ex.getErrorCode().getCode())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
    }
    
    /**
     * Handles custom unique constraint violation exceptions.
     * Maps to 409 Conflict with appropriate error codes.
     */
    @ExceptionHandler(UniqueConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleUniqueConstraintViolation(
            UniqueConstraintViolationException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.warn("Unique constraint violation [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ex.getHttpStatus())
            .error(HttpStatus.valueOf(ex.getHttpStatus()).getReasonPhrase())
            .errorCode(ex.getErrorCode().getCode())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
    }
    
    /**
     * Handles IllegalArgumentException related to business logic violations.
     * Maps uniqueness violations to 409 Conflict.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        String message = ex.getMessage().toLowerCase();

        if (message.contains("already exists") || message.contains("duplicate") || 
            message.contains("unique") || message.contains("already in use")) {
            
            log.warn("Uniqueness violation via IllegalArgumentException [{}] for user [{}]: {}", 
                traceId, userContext, ex.getMessage());
            
            ErrorResponse errorResponse = ErrorResponse.builder()
                .status(409)
                .error("Conflict")
                .errorCode("UNIQUE_CONSTRAINT_VIOLATION")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();
            
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }

        log.warn("Invalid argument [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(400)
            .error("Bad Request")
            .errorCode("INVALID_INPUT")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * Handles database constraint violations.
     * Maps to 409 Conflict with appropriate error codes.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.warn("Data integrity violation [{}] for user [{}]: {}", 
            traceId, userContext, ex.getMessage());
        
        String message = extractUserFriendlyConstraintMessage(ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(409)
            .error("Conflict")
            .errorCode("UNIQUE_CONSTRAINT_VIOLATION")
            .message(message)
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    
    /**
     * Handles access denied exceptions.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.warn("Access denied [{}] for user [{}] to path [{}]", 
            traceId, userContext, request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(403)
            .error("Forbidden")
            .errorCode("ACCESS_DENIED")
            .message("Access denied. Insufficient privileges for this operation")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }
    
    /**
     * Handles all other unexpected exceptions.
     * Provides safe error messages without exposing internal details.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        String userContext = getCurrentUserContext();
        
        log.error("Unexpected error [{}] for user [{}]: ", traceId, userContext, ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(500)
            .error("Internal Server Error")
            .errorCode("INTERNAL_SERVER_ERROR")
            .message("An unexpected error occurred. Please contact support if the problem persists")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
    
    // Helper methods
    
    private String formatFieldError(FieldError fieldError) {
        return String.format("%s: %s", fieldError.getField(), fieldError.getDefaultMessage());
    }
    
    private String extractUserFriendlyConstraintMessage(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage().toLowerCase();
        
        if (message.contains("email")) {
            return "Email address is already in use";
        } else if (message.contains("name")) {
            return "Name is already in use";
        } else if (message.contains("unique")) {
            return "A record with these values already exists";
        } else {
            return "Data constraint violation. Please check your input values";
        }
    }
    
    private String generateTraceId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
    
    private String getCurrentUserContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && 
                !authentication.getPrincipal().equals("anonymousUser")) {
                return authentication.getName();
            }
        } catch (Exception e) {
            // Ignore authentication context errors
        }
        return "anonymous";
    }
}
