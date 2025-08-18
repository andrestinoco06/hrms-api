package com.manager.people.hrms.application.service.assignment;

import org.springframework.stereotype.Component;

import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.EMPLOYEE_NULL_FOR_ASSIGNMENT;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ENTITY_DELETED;

/**
 * Validates that the employee is active for project assignment.
 * Implements Strategy pattern for assignment validation.
 */
@Component
public class ActiveEmployeeValidationStrategy implements AssignmentValidationStrategy {
    
    @Override
    public void validate(EmployeeProject assignment) {
        if (assignment.getEmployee() == null) {
            throw new IllegalArgumentException(EMPLOYEE_NULL_FOR_ASSIGNMENT);
        }
        
        if (!assignment.getEmployee().isActive()) {
            throw new BusinessRuleViolationException(ErrorCode.INACTIVE_EMPLOYEE_ASSIGNMENT,
                String.format(ENTITY_DELETED, "Employee", assignment.getEmployee().getId()));
        }
    }
    
    @Override
    public String getStrategyName() {
        return this.getClass().getSimpleName();
    }
}
