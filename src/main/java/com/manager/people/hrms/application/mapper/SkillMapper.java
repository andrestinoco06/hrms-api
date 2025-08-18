package com.manager.people.hrms.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.manager.people.hrms.application.dto.SkillRequest;
import com.manager.people.hrms.application.dto.SkillResponse;
import com.manager.people.hrms.domain.model.Skill;

/**
 * Skill mapper using MapStruct.
 * Handles skill entity ↔ DTO transformations.
 */
@Mapper(componentModel = "spring")
public interface SkillMapper {
    
    SkillMapper INSTANCE = Mappers.getMapper(SkillMapper.class);
    
    /**
     * Maps Skill entity to response DTO.
     */
    SkillResponse toResponse(Skill skill);
    
    /**
     * Maps create request to Skill entity.
     */
    default Skill toEntity(SkillRequest.Create request) {
        if (request == null) {
            return null;
        }
        
        Skill skill = new Skill();
        skill.setName(request.name());
        skill.setCategory(request.category());
        
        return skill;
    }
    
    /**
     * Updates existing Skill entity with update request.
     * Supports partial updates with null-value ignore strategy.
     */
    default void updateEntity(Skill skill, SkillRequest.Update request) {
        if (request == null || skill == null) {
            return;
        }
        
        if (request.name() != null) {
            skill.setName(request.name());
        }
        if (request.category() != null) {
            skill.setCategory(request.category());
        }
    }
}
