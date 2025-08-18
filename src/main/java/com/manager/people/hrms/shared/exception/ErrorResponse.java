package com.manager.people.hrms.shared.exception;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standardized error response DTO.
 * Provides consistent error format across all API endpoints with optional detailed information.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime timestamp,
    
    int status,
    
    String error,
    
    String errorCode,
    
    String message,
    
    String path,
    
    List<String> details,
    
    String traceId
) {
    
    /**
     * Builder for ErrorResponse with fluent API.
     */
    public static class Builder {
        private LocalDateTime timestamp = LocalDateTime.now();
        private int status;
        private String error;
        private String errorCode;
        private String message;
        private String path;
        private List<String> details;
        private String traceId;
        
        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public Builder status(int status) {
            this.status = status;
            return this;
        }
        
        public Builder error(String error) {
            this.error = error;
            return this;
        }
        
        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder path(String path) {
            this.path = path;
            return this;
        }
        
        public Builder details(List<String> details) {
            this.details = details;
            return this;
        }
        
        public Builder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }
        
        public ErrorResponse build() {
            return new ErrorResponse(timestamp, status, error, errorCode, message, path, details, traceId);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }

    public static ErrorResponse badRequest(String message, String path) {
        return builder()
            .status(400)
            .error("Bad Request")
            .errorCode("INVALID_INPUT")
            .message(message)
            .path(path)
            .build();
    }
    
    public static ErrorResponse notFound(String message, String path) {
        return builder()
            .status(404)
            .error("Not Found")
            .errorCode("ENTITY_NOT_FOUND")
            .message(message)
            .path(path)
            .build();
    }
    
    public static ErrorResponse conflict(String message, String path) {
        return builder()
            .status(409)
            .error("Conflict")
            .errorCode("UNIQUE_CONSTRAINT_VIOLATION")
            .message(message)
            .path(path)
            .build();
    }
    
    public static ErrorResponse unprocessableEntity(String message, String path) {
        return builder()
            .status(422)
            .error("Unprocessable Entity")
            .errorCode("BUSINESS_RULE_VIOLATION")
            .message(message)
            .path(path)
            .build();
    }
    
    public static ErrorResponse internalServerError(String message, String path) {
        return builder()
            .status(500)
            .error("Internal Server Error")
            .errorCode("INTERNAL_SERVER_ERROR")
            .message(message)
            .path(path)
            .build();
    }
}
