package com.manager.people.hrms.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Department request DTOs.
 * Using sealed interface pattern for type safety and clarity.
 */
public sealed interface DepartmentRequest 
    permits DepartmentRequest.Create, DepartmentRequest.Update {
    
    /**
     * Create department request.
     */
    record Create(
        @NotBlank(message = "Department name is required")
        @Size(max = 100, message = "Department name must not exceed 100 characters")
        String name,
        
        @Size(max = 100, message = "Location must not exceed 100 characters")
        String location,
        
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,
        
        Boolean active
    ) implements DepartmentRequest {}
    
    /**
     * Update department request.
     */
    record Update(
        @Size(max = 100, message = "Department name must not exceed 100 characters")
        String name,
        
        @Size(max = 100, message = "Location must not exceed 100 characters")
        String location,
        
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,
        
        Boolean active
    ) implements DepartmentRequest {}
}
