package com.manager.people.hrms.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.repository.EmployeeRepository;

/**
 * JPA implementation of EmployeeRepository.
 * Extends JpaSpecificationExecutor for complex filtering as required by specifications.
 */
@Repository
public interface EmployeeJpaRepository extends JpaRepository<Employee, Long>, 
                                             JpaSpecificationExecutor<Employee>, 
                                             EmployeeRepository {
    
    // Spring Data JPA automatically implements:
    // - save(Employee)
    // - findById(Long)
    // - findAll(Pageable)
    // - findAll(Specification<Employee>, Pageable) - from JpaSpecificationExecutor
    // - deleteById(Long)
    
    // Custom methods inherited from EmployeeRepository:
    // - findByEmail(String) - auto-implemented by method name
    // - findByDeletedFalse(Pageable) - auto-implemented by method name
    // - existsByEmail(String) - auto-implemented by method name
    // - existsByEmailAndIdNot(String, Long) - auto-implemented by method name
}
