package com.manager.people.hrms.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manager.people.hrms.domain.model.Skill;
import com.manager.people.hrms.domain.model.SkillCategory;
import com.manager.people.hrms.domain.repository.SkillRepository;

/**
 * JPA implementation of SkillRepository.
 * Spring Data JPA automatically implements all methods from the interface.
 */
@Repository
public interface SkillJpaRepository extends JpaRepository<Skill, Long>, SkillRepository {
    
    // Spring Data JPA automatically implements:
    // - save(Skill)
    // - findById(Long)
    // - findAll(Pageable)
    // - deleteById(Long)
    // - findAllById(Iterable<Long>) - matches JpaRepository signature exactly
    
    // Custom methods inherited from SkillRepository:
    // - existsByName(String) - auto-implemented by method name
    // - existsByNameAndIdNot(String, Long) - auto-implemented by method name
    
}
