package com.manager.people.hrms.shared.exception;

/**
 * Error codes enumeration for consistent error handling.
 * Maps business errors to HTTP status codes with descriptive error types.
 */
public enum ErrorCode {
    
    // 400 - Bad Request
    INVALID_INPUT(400, "INVALID_INPUT"),
    VALIDATION_FAILED(400, "VALIDATION_FAILED"),
    MALFORMED_REQUEST(400, "MALFORMED_REQUEST"),
    
    // 404 - Not Found  
    ENTITY_NOT_FOUND(404, "ENTITY_NOT_FOUND"),
    DEPARTMENT_NOT_FOUND(404, "DEPARTMENT_NOT_FOUND"),
    EMPLOYEE_NOT_FOUND(404, "EMPLOYEE_NOT_FOUND"),
    SKILL_NOT_FOUND(404, "SKILL_NOT_FOUND"),
    PROJECT_NOT_FOUND(404, "PROJECT_NOT_FOUND"),
    ASSIGNMENT_NOT_FOUND(404, "ASSIGNMENT_NOT_FOUND"),
    
    // 409 - Conflict
    UNIQUE_CONSTRAINT_VIOLATION(409, "UNIQUE_CONSTRAINT_VIOLATION"),
    EMAIL_ALREADY_EXISTS(409, "EMAIL_ALREADY_EXISTS"),
    NAME_ALREADY_EXISTS(409, "NAME_ALREADY_EXISTS"),
    ASSIGNMENT_ALREADY_EXISTS(409, "ASSIGNMENT_ALREADY_EXISTS"),
    
    // 422 - Unprocessable Entity
    BUSINESS_RULE_VIOLATION(422, "BUSINESS_RULE_VIOLATION"),
    ALLOCATION_LIMIT_EXCEEDED(422, "ALLOCATION_LIMIT_EXCEEDED"),
    INACTIVE_EMPLOYEE_ASSIGNMENT(422, "INACTIVE_EMPLOYEE_ASSIGNMENT"),
    INVALID_DATE_RANGE(422, "INVALID_DATE_RANGE"),
    DELETED_ENTITY_OPERATION(422, "DELETED_ENTITY_OPERATION"),
    
    // 500 - Internal Server Error
    INTERNAL_SERVER_ERROR(500, "INTERNAL_SERVER_ERROR"),
    DATABASE_ERROR(500, "DATABASE_ERROR"),
    UNEXPECTED_ERROR(500, "UNEXPECTED_ERROR");
    
    private final int httpStatus;
    private final String code;
    
    ErrorCode(int httpStatus, String code) {
        this.httpStatus = httpStatus;
        this.code = code;
    }
    
    public int getHttpStatus() {
        return httpStatus;
    }
    
    public String getCode() {
        return code;
    }
}
