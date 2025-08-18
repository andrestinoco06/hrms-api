package com.manager.people.hrms.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.repository.EmployeeProjectRepository;

/**
 * JPA implementation of EmployeeProjectRepository.
 * Handles employee-project assignments with custom queries for business rules.
 */
@Repository
public interface EmployeeProjectJpaRepository extends JpaRepository<EmployeeProject, Long>, 
                                                    EmployeeProjectRepository {
    
    // Spring Data JPA automatically implements:
    // - save(EmployeeProject)
    
    // Custom methods inherited from EmployeeProjectRepository:
    // - findByEmployeeIdAndAssignmentDateBetween(...) - auto-implemented by method name
    // - existsByEmployeeIdAndProjectId(...) - auto-implemented by method name
    // - findByProjectId(Long, Pageable) - auto-implemented by method name
    
    /**
     * Custom delete method for removing specific employee-project assignment.
     * Uses @Modifying + @Query since deleteByEmployeeIdAndProjectId is complex.
     */
    @Modifying
    @Query("DELETE FROM EmployeeProject ep WHERE ep.employee.id = :employeeId AND ep.project.id = :projectId")
    void deleteByEmployeeIdAndProjectId(@Param("employeeId") Long employeeId, 
                                       @Param("projectId") Long projectId);
}
