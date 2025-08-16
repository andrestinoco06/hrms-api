package com.manager.people.hrms.application.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.repository.DepartmentRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import static com.manager.people.hrms.shared.exception.ErrorMessages.DEPARTMENT_NAME_EXISTS;
import static com.manager.people.hrms.shared.exception.ErrorMessages.DEPARTMENT_NOT_FOUND;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Department service for CRUD operations and business logic.
 * Applies SRP - handles all department-related operations.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    
    /**
     * Creates a new department.
     */
    public Department createDepartment(String name, String location, String phone, Boolean active) {
        log.debug("Creating department with name: {}", name);

        if (departmentRepository.existsByName(name)) {
            throw new UniqueConstraintViolationException(ErrorCode.NAME_ALREADY_EXISTS, 
                String.format(DEPARTMENT_NAME_EXISTS, name));
        }
        
        Department department = Department.builder()
            .name(name)
            .location(location)
            .phone(phone)
            .active(active != null ? active : true)
            .build();
        
        Department saved = departmentRepository.save(department);
        log.info("Created department with ID: {} and name: {}", saved.getId(), saved.getName());
        
        return saved;
    }
    
    /**
     * Updates an existing department.
     */
    public Department updateDepartment(Long id, String name, String location, String phone, Boolean active) {
        log.debug("Updating department with ID: {}", id);
        
        Department department = findByIdOrThrow(id);
        
        if (name != null && !name.equals(department.getName()) &&
            departmentRepository.existsByNameAndIdNot(name, id)) {
            throw new IllegalArgumentException(String.format(DEPARTMENT_NAME_EXISTS, name));
        }
        
        if (name != null) department.setName(name);
        if (location != null) department.setLocation(location);
        if (phone != null) department.setPhone(phone);
        if (active != null) department.setActive(active);
        
        Department updated = departmentRepository.save(department);
        log.info("Updated department with ID: {}", updated.getId());
        
        return updated;
    }
    
    /**
     * Finds a department by ID.
     */
    @Transactional(readOnly = true)
    public Optional<Department> findById(Long id) {
        log.debug("Finding department by ID: {}", id);
        return departmentRepository.findById(id);
    }
    
    /**
     * Finds all departments with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Department> findAll(Pageable pageable) {
        log.debug("Finding all departments with pagination: {}", pageable);
        return departmentRepository.findAll(pageable);
    }
    
    /**
     * Deletes a department by ID.
     * Note: Hard delete - only for ADMIN role.
     */
    public void deleteDepartment(Long id) {
        log.debug("Deleting department with ID: {}", id);
        
        Department department = findByIdOrThrow(id);
        
        departmentRepository.deleteById(id);
        log.info("Deleted department with ID: {}", id);
    }
    
    /**
     * Helper method to find department or throw exception.
     */
    private Department findByIdOrThrow(Long id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(String.format(DEPARTMENT_NOT_FOUND, id)));
    }
}
