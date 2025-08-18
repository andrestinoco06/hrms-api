package com.manager.people.hrms.application.dto;

import java.time.LocalDate;

import com.manager.people.hrms.domain.model.ProjectRole;

import jakarta.validation.constraints.NotNull;

import com.manager.people.hrms.shared.validation.ValidAllocationPercentage;

/**
 * Assignment request DTOs for employee-project assignments.
 */
public sealed interface AssignmentRequest 
    permits AssignmentRequest.Create, AssignmentRequest.Update {
    
    /**
     * Create assignment request.
     */
    record Create(
        @NotNull(message = "Employee ID is required")
        Long employeeId,
        
        @NotNull(message = "Project role is required")
        ProjectRole role,
        
        @NotNull(message = "Allocation percentage is required")
        @ValidAllocationPercentage
        Integer allocationPercentage,
        
        @NotNull(message = "Assignment date is required")
        LocalDate assignmentDate
    ) implements AssignmentRequest {}
    
    /**
     * Update assignment request.
     */
    record Update(
        ProjectRole role,
        
        @ValidAllocationPercentage
        Integer allocationPercentage,
        
        LocalDate assignmentDate
    ) implements AssignmentRequest {}
}
