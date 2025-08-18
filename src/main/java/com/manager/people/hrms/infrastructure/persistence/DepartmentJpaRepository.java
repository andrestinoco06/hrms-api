package com.manager.people.hrms.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.repository.DepartmentRepository;

/**
 * JPA implementation of DepartmentRepository.
 * Spring Data JPA automatically implements all methods from the interface.
 */
@Repository
public interface DepartmentJpaRepository extends JpaRepository<Department, Long>, DepartmentRepository {
    
    // Spring Data JPA automatically implements:
    // - save(Department)
    // - findById(Long)
    // - findAll(Pageable)
    // - deleteById(Long)
    
    // Custom methods inherited from DepartmentRepository:
    // - existsByName(String) - auto-implemented by method name
    // - existsByNameAndIdNot(String, Long) - auto-implemented by method name
}
