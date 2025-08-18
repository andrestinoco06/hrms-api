package com.manager.people.hrms.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.manager.people.hrms.domain.model.EmployeeStatus;
import com.manager.people.hrms.domain.model.Gender;

/**
 * Employee response DTO.
 * Complex response with nested department and skills information.
 */
public record EmployeeResponse(
    Long id,
    String name,
    String email,
    String phone,
    Gender gender,
    EmployeeStatus status,
    LocalDate hireDate,
    BigDecimal annualSalary,
    Boolean deleted,
    DepartmentSummary department,
    List<SkillSummary> skills,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {
    
    /**
     * Nested department summary for employee response.
     */
    public record DepartmentSummary(
        Long id,
        String name,
        String location
    ) {}
    
    /**
     * Nested skill summary for employee response.
     */
    public record SkillSummary(
        Long id,
        String name,
        String category
    ) {}
}
