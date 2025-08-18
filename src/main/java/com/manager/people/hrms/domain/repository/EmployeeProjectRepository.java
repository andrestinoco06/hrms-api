package com.manager.people.hrms.domain.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.domain.model.EmployeeProject;

/**
 * EmployeeProject repository interface.
 * Gestión de asignaciones empleado-proyecto según requerimientos.
 */
public interface EmployeeProjectRepository {
    
    EmployeeProject save(EmployeeProject employeeProject);
    
    List<EmployeeProject> findByEmployeeIdAndAssignmentDateBetween(
        Long employeeId, LocalDate startDate, LocalDate endDate);
    
    boolean existsByEmployeeIdAndProjectId(Long employeeId, Long projectId);
    
    void deleteByEmployeeIdAndProjectId(Long employeeId, Long projectId);
    
    Page<EmployeeProject> findByProjectId(Long projectId, Pageable pageable);
}
