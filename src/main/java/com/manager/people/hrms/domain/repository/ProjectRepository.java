package com.manager.people.hrms.domain.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.manager.people.hrms.domain.model.Project;

/**
 * Project repository interface.
 * Defines data access operations for projects with filtering capabilities.
 */
public interface ProjectRepository {
    
    Project save(Project project);
    
    Optional<Project> findById(Long id);
    
    Page<Project> findAll(Pageable pageable);
    
    Page<Project> findAll(Specification<Project> spec, Pageable pageable);
    
    Page<Project> findByDeletedFalse(Pageable pageable);
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIdNot(String name, Long id);
    
    void deleteById(Long id);
}
