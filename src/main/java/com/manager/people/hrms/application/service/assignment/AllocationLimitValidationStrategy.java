package com.manager.people.hrms.application.service.assignment;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.repository.EmployeeProjectRepository;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ALLOCATION_LIMIT_EXCEEDED;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ALLOCATION_PERCENTAGE_INVALID;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ASSIGNMENT_DATE_NULL;
import static com.manager.people.hrms.shared.exception.ErrorMessages.EMPLOYEE_ID_NULL_FOR_ALLOCATION;

import lombok.RequiredArgsConstructor;

/**
 * Validates that employee allocation doesn't exceed 100% in overlapping date ranges.
 * Implements Strategy pattern for assignment validation.
 */
@Component
@RequiredArgsConstructor
public class AllocationLimitValidationStrategy implements AssignmentValidationStrategy {
    
    private final EmployeeProjectRepository employeeProjectRepository;
    
    @Override
    public void validate(EmployeeProject assignment) {
        if (assignment.getEmployee() == null || assignment.getEmployee().getId() == null) {
            throw new IllegalArgumentException(EMPLOYEE_ID_NULL_FOR_ALLOCATION);
        }
        
        if (assignment.getAllocationPercentage() == null || 
            assignment.getAllocationPercentage() < 0 || 
            assignment.getAllocationPercentage() > 100) {
            throw new IllegalArgumentException(String.format(ALLOCATION_PERCENTAGE_INVALID, 0, 100));
        }
        
        LocalDate assignmentDate = assignment.getAssignmentDate();
        if (assignmentDate == null) {
            throw new IllegalArgumentException(ASSIGNMENT_DATE_NULL);
        }

        LocalDate rangeStart = assignmentDate.minusDays(30); // 30 days overlap window
        LocalDate rangeEnd = assignmentDate.plusDays(30);
        
        List<EmployeeProject> overlappingAssignments = employeeProjectRepository
            .findByEmployeeIdAndAssignmentDateBetween(
                assignment.getEmployee().getId(), 
                rangeStart, 
                rangeEnd);
        
        int totalAllocation = assignment.getAllocationPercentage();
        for (EmployeeProject existing : overlappingAssignments) {
            if (existing.getId() != null && existing.getId().equals(assignment.getId())) {
                continue;
            }
            totalAllocation += existing.getAllocationPercentage();
        }
        
        if (totalAllocation > 100) {
            throw new BusinessRuleViolationException(ErrorCode.ALLOCATION_LIMIT_EXCEEDED,
                String.format(ALLOCATION_LIMIT_EXCEEDED,
                    totalAllocation - assignment.getAllocationPercentage(),
                    assignment.getAllocationPercentage(),
                    totalAllocation));
        }
    }
    
    @Override
    public String getStrategyName() {
        return this.getClass().getSimpleName();
    }
}
