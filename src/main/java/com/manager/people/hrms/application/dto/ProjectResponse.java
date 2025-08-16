package com.manager.people.hrms.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.manager.people.hrms.domain.model.ProjectStatus;

/**
 * Project response DTO.
 */
public record ProjectResponse(
    Long id,
    String name,
    String client,
    LocalDate startDate,
    LocalDate endDate,
    ProjectStatus status,
    Boolean deleted,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {}
