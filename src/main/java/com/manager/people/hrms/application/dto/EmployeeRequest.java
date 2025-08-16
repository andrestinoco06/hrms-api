package com.manager.people.hrms.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.manager.people.hrms.domain.model.EmployeeStatus;
import com.manager.people.hrms.domain.model.Gender;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * Employee request DTOs.
 * Complex DTOs with nested relationships and validations.
 */
public sealed interface EmployeeRequest 
    permits EmployeeRequest.Create, EmployeeRequest.Update {
    
    /**
     * Create employee request.
     */
    record Create(
        @NotBlank(message = "Employee name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,
        
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,
        
        @NotNull(message = "Gender is required")
        Gender gender,
        
        @NotNull(message = "Hire date is required")
        @PastOrPresent(message = "Hire date cannot be in the future")
        LocalDate hireDate,
        
        @NotNull(message = "Annual salary is required")
        @DecimalMin(value = "0.01", message = "Annual salary must be positive")
        BigDecimal annualSalary,
        
        @NotNull(message = "Department ID is required")
        Long departmentId,
        
        List<Long> skillIds
    ) implements EmployeeRequest {}
    
    /**
     * Update employee request.
     */
    record Update(
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,
        
        @Email(message = "Invalid email format")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,
        
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,
        
        Gender gender,
        
        @PastOrPresent(message = "Hire date cannot be in the future")
        LocalDate hireDate,
        
        @DecimalMin(value = "0.01", message = "Annual salary must be positive")
        BigDecimal annualSalary,
        
        EmployeeStatus status,
        
        Long departmentId,
        
        List<Long> skillIds
    ) implements EmployeeRequest {}
}
