package com.manager.people.hrms.application.dto;

import java.time.LocalDateTime;

import com.manager.people.hrms.domain.model.SkillCategory;

/**
 * Skill response DTO.
 */
public record SkillResponse(
    Long id,
    String name,
    SkillCategory category,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {}
