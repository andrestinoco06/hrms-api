package com.manager.people.hrms.domain.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.manager.people.hrms.domain.model.Employee;

/**
 * Employee repository interface.
 * Defines data access operations for employees with filtering capabilities.
 */
public interface EmployeeRepository {
    
    Employee save(Employee employee);
    
    Optional<Employee> findById(Long id);
    
    Optional<Employee> findByEmail(String email);
    
    Page<Employee> findAll(Pageable pageable);
    
    Page<Employee> findAll(Specification<Employee> spec, Pageable pageable);
    
    Page<Employee> findByDeletedFalse(Pageable pageable);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmailAndIdNot(String email, Long id);
    
    void deleteById(Long id);
}
