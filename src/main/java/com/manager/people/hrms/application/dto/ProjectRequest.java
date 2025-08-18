package com.manager.people.hrms.application.dto;

import java.time.LocalDate;

import com.manager.people.hrms.domain.model.ProjectStatus;
import com.manager.people.hrms.shared.validation.ValidProjectDateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Project request DTOs.
 */
public sealed interface ProjectRequest 
    permits ProjectRequest.Create, ProjectRequest.Update {
    
    /**
     * Create project request.
     */
    @ValidProjectDateRange
    record Create(
        @NotBlank(message = "Project name is required")
        @Size(max = 100, message = "Project name must not exceed 100 characters")
        String name,
        
        @NotBlank(message = "Client is required")
        @Size(max = 100, message = "Client must not exceed 100 characters")
        String client,
        
        @NotNull(message = "Start date is required")
        LocalDate startDate,
        
        LocalDate endDate,
        
        ProjectStatus status
    ) implements ProjectRequest {}
    
    /**
     * Update project request.
     */
    @ValidProjectDateRange
    record Update(
        @Size(max = 100, message = "Project name must not exceed 100 characters")
        String name,
        
        @Size(max = 100, message = "Client must not exceed 100 characters")
        String client,
        
        LocalDate startDate,
        
        LocalDate endDate,
        
        ProjectStatus status
    ) implements ProjectRequest {}
}
