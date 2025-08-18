package com.manager.people.hrms.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.manager.people.hrms.domain.model.ProjectRole;

/**
 * Assignment response DTO with nested employee and project summaries.
 */
public record AssignmentResponse(
    Long id,
    EmployeeSummary employee,
    ProjectSummary project,
    ProjectRole role,
    Integer allocationPercentage,
    LocalDate assignmentDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {
    
    /**
     * Nested employee summary for assignment response.
     */
    public record EmployeeSummary(
        Long id,
        String name,
        String email,
        String status
    ) {}
    
    /**
     * Nested project summary for assignment response.
     */
    public record ProjectSummary(
        Long id,
        String name,
        String client,
        String status
    ) {}
}
