package com.manager.people.hrms.application.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manager.people.hrms.application.service.assignment.EmployeeProjectFactory;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectRole;
import com.manager.people.hrms.domain.repository.EmployeeProjectRepository;
import com.manager.people.hrms.domain.repository.EmployeeRepository;
import com.manager.people.hrms.domain.repository.ProjectRepository;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.EntityNotFoundException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ASSIGNMENT_ALREADY_EXISTS;
import static com.manager.people.hrms.shared.exception.ErrorMessages.ASSIGNMENT_NOT_FOUND;
import static com.manager.people.hrms.shared.exception.ErrorMessages.EMPLOYEE_NOT_FOUND;
import static com.manager.people.hrms.shared.exception.ErrorMessages.EMPLOYEE_PROJECT_ID_NULL;
import static com.manager.people.hrms.shared.exception.ErrorMessages.PROJECT_NOT_FOUND;
import static com.manager.people.hrms.shared.exception.ErrorMessages.PROJECT_ROLE_NULL;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing employee-project assignments.
 * Uses Factory and Strategy patterns for assignment creation and validation.
 * Implements the complex business rule: allocation sum must not exceed 100%.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProjectAssignmentService {
    
    private final EmployeeProjectRepository employeeProjectRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeProjectFactory employeeProjectFactory;
    
    /**
     * Assigns an employee to a project with role and allocation percentage.
     * Validates all business rules through Strategy pattern.
     * 
     * @param employeeId the employee ID
     * @param projectId the project ID
     * @param role the role in the project
     * @param allocationPercentage allocation percentage (0-100)
     * @param assignmentDate the assignment date
     * @return the created assignment
     * @throws IllegalArgumentException if validation fails
     */
    public EmployeeProject assignEmployeeToProject(Long employeeId, Long projectId, 
                                                  ProjectRole role, Integer allocationPercentage,
                                                  LocalDate assignmentDate) {
        log.debug("Assigning employee {} to project {} with role {} and {}% allocation", 
            employeeId, projectId, role, allocationPercentage);
        
        if (employeeId == null || projectId == null) {
            throw new IllegalArgumentException(EMPLOYEE_PROJECT_ID_NULL);
        }
        
        if (role == null) {
            throw new IllegalArgumentException(PROJECT_ROLE_NULL);
        }
        
        if (assignmentDate == null) {
            assignmentDate = LocalDate.now();
        }
        
        if (employeeProjectRepository.existsByEmployeeIdAndProjectId(employeeId, projectId)) {
            throw new BusinessRuleViolationException(ErrorCode.BUSINESS_RULE_VIOLATION, ASSIGNMENT_ALREADY_EXISTS);
        }
        
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new IllegalArgumentException(String.format(EMPLOYEE_NOT_FOUND, employeeId)));
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new IllegalArgumentException(String.format(PROJECT_NOT_FOUND, projectId)));
        
        EmployeeProject assignment = employeeProjectFactory.createAssignment(
            employee, project, role, allocationPercentage, assignmentDate);
        
        EmployeeProject saved = employeeProjectRepository.save(assignment);
        
        log.info("Successfully assigned employee {} to project {} with ID: {}", 
            employeeId, projectId, saved.getId());
        
        return saved;
    }
    
    /**
     * Removes an employee from a project.
     * 
     * @param employeeId the employee ID
     * @param projectId the project ID
     * @throws IllegalArgumentException if assignment doesn't exist
     */
    public void removeEmployeeFromProject(Long employeeId, Long projectId) {
        log.debug("Removing employee {} from project {}", employeeId, projectId);
        
        if (employeeId == null || projectId == null) {
            throw new IllegalArgumentException(EMPLOYEE_PROJECT_ID_NULL);
        }
        
        if (!employeeProjectRepository.existsByEmployeeIdAndProjectId(employeeId, projectId)) {
            throw new BusinessRuleViolationException(ErrorCode.BUSINESS_RULE_VIOLATION,
                String.format(ASSIGNMENT_NOT_FOUND, employeeId, projectId));
        }
        
        employeeProjectRepository.deleteByEmployeeIdAndProjectId(employeeId, projectId);
        
        log.info("Successfully removed employee {} from project {}", employeeId, projectId);
    }
    
    /**
     * Updates an existing assignment (role or allocation).
     * This is essentially a remove + create operation to ensure all validations run.
     * 
     * @param employeeId the employee ID
     * @param projectId the project ID
     * @param newRole the new role
     * @param newAllocationPercentage the new allocation percentage
     * @param newAssignmentDate the new assignment date
     * @return the updated assignment
     */
    public EmployeeProject updateAssignment(Long employeeId, Long projectId, 
                                          ProjectRole newRole, Integer newAllocationPercentage,
                                          LocalDate newAssignmentDate) {
        log.debug("Updating assignment for employee {} in project {}", employeeId, projectId);
        
        removeEmployeeFromProject(employeeId, projectId);
        
        return assignEmployeeToProject(employeeId, projectId, newRole,
                                     newAllocationPercentage, newAssignmentDate);
    }
    
    /**
     * Gets all assignments for a specific project with pagination and sorting.
     * This is a read-only operation suitable for all roles.
     * 
     * @param projectId the project ID
     * @param pageable pagination and sorting parameters
     * @return page of assignments for the project
     * @throws EntityNotFoundException if project not found
     */
    @Transactional(readOnly = true)
    public Page<EmployeeProject> getProjectAssignments(Long projectId, Pageable pageable) {
        log.debug("Getting assignments for project {} with pagination: {}", projectId, pageable);
        
        projectRepository.findById(projectId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND, String.format(PROJECT_NOT_FOUND, projectId)));
        
        return employeeProjectRepository.findByProjectId(projectId, pageable);
    }
}
