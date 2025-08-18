package com.manager.people.hrms.application.dto;

import com.manager.people.hrms.domain.model.SkillCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Skill request DTOs.
 * Using sealed interface pattern for type safety.
 */
public sealed interface SkillRequest 
    permits SkillRequest.Create, SkillRequest.Update {
    
    /**
     * Create skill request.
     */
    record Create(
        @NotBlank(message = "Skill name is required")
        @Size(max = 50, message = "Skill name must not exceed 50 characters")
        String name,
        
        @NotNull(message = "Skill category is required")
        SkillCategory category
    ) implements SkillRequest {}
    
    /**
     * Update skill request.
     */
    record Update(
        @Size(max = 50, message = "Skill name must not exceed 50 characters")
        String name,
        
        SkillCategory category
    ) implements SkillRequest {}
}
