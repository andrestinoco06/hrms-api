package com.manager.people.hrms.application.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manager.people.hrms.domain.model.Skill;
import com.manager.people.hrms.domain.model.SkillCategory;
import com.manager.people.hrms.domain.repository.SkillRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.SKILL_NAME_EXISTS;
import static com.manager.people.hrms.shared.exception.ErrorMessages.SKILL_NOT_FOUND;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Skill service for CRUD operations and business logic.
 * Applies SRP - handles all skill-related operations.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SkillService {
    
    private final SkillRepository skillRepository;
    
    /**
     * Creates a new skill.
     */
    public Skill createSkill(String name, SkillCategory category) {
        log.debug("Creating skill with name: {} and category: {}", name, category);
        
        if (skillRepository.existsByName(name)) {
            throw new UniqueConstraintViolationException(ErrorCode.NAME_ALREADY_EXISTS, 
                String.format(SKILL_NAME_EXISTS, name));
        }
        
        Skill skill = Skill.builder()
            .name(name)
            .category(category)
            .build();
        
        Skill saved = skillRepository.save(skill);
        log.info("Created skill with ID: {} and name: {}", saved.getId(), saved.getName());
        
        return saved;
    }
    
    /**
     * Updates an existing skill.
     */
    public Skill updateSkill(Long id, String name, SkillCategory category) {
        log.debug("Updating skill with ID: {}", id);
        
        Skill skill = findByIdOrThrow(id);
        
        if (name != null && !name.equals(skill.getName()) &&
            skillRepository.existsByNameAndIdNot(name, id)) {
            throw new IllegalArgumentException(String.format(SKILL_NAME_EXISTS, name));
        }
        
        if (name != null) skill.setName(name);
        if (category != null) skill.setCategory(category);
        
        Skill updated = skillRepository.save(skill);
        log.info("Updated skill with ID: {}", updated.getId());
        
        return updated;
    }
    
    /**
     * Finds a skill by ID.
     */
    @Transactional(readOnly = true)
    public Optional<Skill> findById(Long id) {
        log.debug("Finding skill by ID: {}", id);
        return skillRepository.findById(id);
    }
    
    /**
     * Finds all skills with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Skill> findAll(Pageable pageable) {
        log.debug("Finding all skills with pagination: {}", pageable);
        return skillRepository.findAll(pageable);
    }
    
    /**
     * Deletes a skill by ID.
     * Note: Hard delete - only for ADMIN role.
     */
    public void deleteSkill(Long id) {
        log.debug("Deleting skill with ID: {}", id);
        
        Skill skill = findByIdOrThrow(id);

        skillRepository.deleteById(id);
        log.info("Deleted skill with ID: {}", id);
    }
    
    /**
     * Helper method to find skill or throw exception.
     */
    private Skill findByIdOrThrow(Long id) {
        return skillRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(String.format(SKILL_NOT_FOUND, id)));
    }
}
