package com.manager.people.hrms.shared.exception;

/**
 * Exception thrown when business rules are violated.
 * Maps to HTTP 422 status with specific error codes per rule violation.
 */
public class BusinessRuleViolationException extends BusinessException {
    
    public BusinessRuleViolationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public static BusinessRuleViolationException allocationLimitExceeded(int currentTotal, int newAllocation) {
        return new BusinessRuleViolationException(
            ErrorCode.ALLOCATION_LIMIT_EXCEEDED,
            String.format("Allocation would exceed 100%%. Current: %d%%, New: %d%%, Total: %d%%", 
                currentTotal - newAllocation, newAllocation, currentTotal)
        );
    }
    
    public static BusinessRuleViolationException inactiveEmployeeAssignment(Long employeeId) {
        return new BusinessRuleViolationException(
            ErrorCode.INACTIVE_EMPLOYEE_ASSIGNMENT,
            String.format("Cannot assign inactive employee (ID: %d) to project", employeeId)
        );
    }
    
    public static BusinessRuleViolationException invalidDateRange(String startDate, String endDate) {
        return new BusinessRuleViolationException(
            ErrorCode.INVALID_DATE_RANGE,
            String.format("End date (%s) cannot be before start date (%s)", endDate, startDate)
        );
    }
    
    public static BusinessRuleViolationException deletedEntityOperation(String entityType, Long id) {
        return new BusinessRuleViolationException(
            ErrorCode.DELETED_ENTITY_OPERATION,
            String.format("Cannot perform operation on deleted %s (ID: %d)", entityType, id)
        );
    }
}
