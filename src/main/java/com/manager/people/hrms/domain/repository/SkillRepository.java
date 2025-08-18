package com.manager.people.hrms.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.domain.model.Skill;

/**
 * Skill repository interface.
 * CRUD básico para skills según requerimientos.
 */
public interface SkillRepository {
    
    Skill save(Skill skill);
    
    Optional<Skill> findById(Long id);
    
    Page<Skill> findAll(Pageable pageable);
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIdNot(String name, Long id);
    
    void deleteById(Long id);
    
    List<Skill> findAllById(Iterable<Long> ids);
}
