package com.manager.people.hrms.shared.exception;

/**
 * Exception thrown when a requested entity is not found.
 * Maps to HTTP 404 status with specific error codes per entity type.
 */
public class EntityNotFoundException extends BusinessException {
    
    public EntityNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public static EntityNotFoundException department(Long id) {
        return new EntityNotFoundException(
            ErrorCode.DEPARTMENT_NOT_FOUND,
            String.format("Department not found with ID: %d", id)
        );
    }
    
    public static EntityNotFoundException employee(Long id) {
        return new EntityNotFoundException(
            ErrorCode.EMPLOYEE_NOT_FOUND,
            String.format("Employee not found with ID: %d", id)
        );
    }
    
    public static EntityNotFoundException skill(Long id) {
        return new EntityNotFoundException(
            ErrorCode.SKILL_NOT_FOUND,
            String.format("Skill not found with ID: %d", id)
        );
    }
    
    public static EntityNotFoundException project(Long id) {
        return new EntityNotFoundException(
            ErrorCode.PROJECT_NOT_FOUND,
            String.format("Project not found with ID: %d", id)
        );
    }
    
    public static EntityNotFoundException assignment(Long employeeId, Long projectId) {
        return new EntityNotFoundException(
            ErrorCode.ASSIGNMENT_NOT_FOUND,
            String.format("Assignment not found for employee %d and project %d", employeeId, projectId)
        );
    }
}
