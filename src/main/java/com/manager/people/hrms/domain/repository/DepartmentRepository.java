package com.manager.people.hrms.domain.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.domain.model.Department;

/**
 * Department repository interface.
 * Defines data access operations for departments.
 */
public interface DepartmentRepository {
    
    Department save(Department department);
    
    Optional<Department> findById(Long id);
    
    Page<Department> findAll(Pageable pageable);
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIdNot(String name, Long id);
    
    void deleteById(Long id);
}
