package com.manager.people.hrms.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.repository.ProjectRepository;

/**
 * JPA implementation of ProjectRepository.
 * Extends JpaSpecificationExecutor for complex filtering as required by specifications.
 */
@Repository
public interface ProjectJpaRepository extends JpaRepository<Project, Long>, 
                                            JpaSpecificationExecutor<Project>, 
                                            ProjectRepository {
    
    // Spring Data JPA automatically implements:
    // - save(Project)
    // - findById(Long)
    // - findAll(Pageable)
    // - findAll(Specification<Project>, Pageable) - from JpaSpecificationExecutor
    // - deleteById(Long)
    
    // Custom methods inherited from ProjectRepository:
    // - findByDeletedFalse(Pageable) - auto-implemented by method name
    // - existsByName(String) - auto-implemented by method name
    // - existsByNameAndIdNot(String, Long) - auto-implemented by method name
}
