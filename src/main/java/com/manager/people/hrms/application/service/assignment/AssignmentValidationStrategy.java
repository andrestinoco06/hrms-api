package com.manager.people.hrms.application.service.assignment;

import com.manager.people.hrms.domain.model.EmployeeProject;

/**
 * Strategy interface for assignment validation rules.
 * Applies Strategy pattern for different validation scenarios.
 */
public interface AssignmentValidationStrategy {
    
    /**
     * Validates an employee project assignment.
     * 
     * @param assignment the assignment to validate
     * @throws IllegalArgumentException if validation fails
     */
    void validate(EmployeeProject assignment);
    
    /**
     * Returns the validation strategy name for logging/debugging.
     */
    String getStrategyName();
}
