package com.manager.people.hrms.shared.exception;

/**
 * Exception thrown when a unique constraint is violated.
 * Maps to HTTP 409 status with specific error codes per constraint type.
 */
public class UniqueConstraintViolationException extends BusinessException {
    
    public UniqueConstraintViolationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
    
    public UniqueConstraintViolationException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public static UniqueConstraintViolationException email(String email) {
        return new UniqueConstraintViolationException(
            ErrorCode.EMAIL_ALREADY_EXISTS,
            String.format("Email '%s' is already in use", email)
        );
    }
    
    public static UniqueConstraintViolationException departmentName(String name) {
        return new UniqueConstraintViolationException(
            ErrorCode.NAME_ALREADY_EXISTS,
            String.format("Department name '%s' already exists", name)
        );
    }
    
    public static UniqueConstraintViolationException skillName(String name) {
        return new UniqueConstraintViolationException(
            ErrorCode.NAME_ALREADY_EXISTS,
            String.format("Skill name '%s' already exists", name)
        );
    }
    
    public static UniqueConstraintViolationException projectName(String name) {
        return new UniqueConstraintViolationException(
            ErrorCode.NAME_ALREADY_EXISTS,
            String.format("Project name '%s' already exists", name)
        );
    }
    
    public static UniqueConstraintViolationException assignment(Long employeeId, Long projectId) {
        return new UniqueConstraintViolationException(
            ErrorCode.ASSIGNMENT_ALREADY_EXISTS,
            String.format("Employee %d is already assigned to project %d", employeeId, projectId)
        );
    }
}
