package com.manager.people.hrms.application.dto;

import java.time.LocalDateTime;

/**
 * Department response DTO.
 * Immutable record with all department information for API responses.
 */
public record DepartmentResponse(
    Long id,
    String name,
    String location,
    String phone,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {}
