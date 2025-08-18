package com.manager.people.hrms.application.service.assignment;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectRole;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Factory for creating validated EmployeeProject assignments.
 * Implements Factory pattern with strategy validation.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeProjectFactory {
    
    private final List<AssignmentValidationStrategy> validationStrategies;
    
    /**
     * Creates a new employee project assignment with full validation.
     * 
     * @param employee the employee to assign
     * @param project the project to assign to
     * @param role the role in the project
     * @param allocationPercentage allocation percentage (0-100)
     * @param assignmentDate the assignment date
     * @return validated EmployeeProject
     * @throws IllegalArgumentException if validation fails
     */
    public EmployeeProject createAssignment(
            Employee employee,
            Project project,
            ProjectRole role,
            Integer allocationPercentage,
            LocalDate assignmentDate) {
        
        log.debug("Creating assignment for employee {} to project {} with role {} and {}% allocation",
            employee.getId(), project.getId(), role, allocationPercentage);
        
        EmployeeProject assignment = EmployeeProject.builder()
            .employee(employee)
            .project(project)
            .role(role)
            .allocationPercentage(allocationPercentage)
            .assignmentDate(assignmentDate)
            .build();
        
        validateAssignment(assignment);
        
        log.info("Successfully created assignment for employee {} to project {}", 
            employee.getId(), project.getId());
        
        return assignment;
    }
    
    /**
     * Validates assignment using all available strategies.
     */
    private void validateAssignment(EmployeeProject assignment) {
        for (AssignmentValidationStrategy strategy : validationStrategies) {
            try {
                strategy.validate(assignment);
                log.debug("Validation passed: {}", strategy.getStrategyName());
            } catch (Exception e) {
                log.warn("Validation failed for {}: {}", strategy.getStrategyName(), e.getMessage());
                throw e;
            }
        }
    }
}
