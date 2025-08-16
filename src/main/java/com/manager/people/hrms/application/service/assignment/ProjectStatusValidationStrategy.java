package com.manager.people.hrms.application.service.assignment;

import org.springframework.stereotype.Component;

import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ENTITY_DELETED;
import static com.manager.people.hrms.shared.exception.ErrorMessages.PROJECT_NULL_FOR_ASSIGNMENT;

/**
 * Validates that the project is active for employee assignment.
 * Implements Strategy pattern for assignment validation.
 */
@Component
public class ProjectStatusValidationStrategy implements AssignmentValidationStrategy {
    
    @Override
    public void validate(EmployeeProject assignment) {
        if (assignment.getProject() == null) {
            throw new IllegalArgumentException(PROJECT_NULL_FOR_ASSIGNMENT);
        }
        
        if (!assignment.getProject().isActive()) {
            throw new BusinessRuleViolationException(ErrorCode.BUSINESS_RULE_VIOLATION,
                String.format(ENTITY_DELETED, "Project", assignment.getProject().getId()));
        }
    }
    
    @Override
    public String getStrategyName() {
        return this.getClass().getSimpleName();
    }
}
