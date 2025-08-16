package com.manager.people.hrms.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeStatus;
import com.manager.people.hrms.domain.model.Gender;
import com.manager.people.hrms.domain.model.Skill;
import com.manager.people.hrms.domain.repository.DepartmentRepository;
import com.manager.people.hrms.domain.repository.EmployeeRepository;
import com.manager.people.hrms.domain.repository.SkillRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.manager.people.hrms.shared.exception.ErrorMessages.*;

/**
 * Employee service for CRUD operations, soft delete and complex queries.
 * Applies SRP - handles all employee-related operations including filtering.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final SkillRepository skillRepository;
    
    /**
     * Creates a new employee.
     */
    public Employee createEmployee(String name, String email, String phone, Gender gender, 
                                 LocalDate hireDate, BigDecimal annualSalary, Long departmentId, 
                                 List<Long> skillIds) {
        log.debug("Creating employee with email: {}", email);
        
        if (employeeRepository.existsByEmail(email)) {
            throw new UniqueConstraintViolationException(ErrorCode.EMAIL_ALREADY_EXISTS, 
                String.format(EMPLOYEE_EMAIL_EXISTS, email));
        }
        
        Department department = departmentRepository.findById(departmentId)
            .orElseThrow(() -> new IllegalArgumentException(String.format(DEPARTMENT_NOT_FOUND, departmentId)));
        
        List<Skill> skills = validateAndGetSkills(skillIds);
        
        Employee employee = Employee.builder()
            .name(name)
            .email(email)
            .phone(phone)
            .gender(gender)
            .status(EmployeeStatus.ACTIVE)
            .hireDate(hireDate)
            .annualSalary(annualSalary)
            .department(department)
            .skills(skills)
            .deleted(false)
            .build();
        
        Employee saved = employeeRepository.save(employee);
        log.info("Created employee with ID: {} and email: {}", saved.getId(), saved.getEmail());
        
        return saved;
    }
    
    /**
     * Updates an existing employee.
     */
    public Employee updateEmployee(Long id, String name, String email, String phone, Gender gender,
                                 LocalDate hireDate, BigDecimal annualSalary, EmployeeStatus status,
                                 Long departmentId, List<Long> skillIds) {
        log.debug("Updating employee with ID: {}", id);
        
        Employee employee = findActiveByIdOrThrow(id);
        
        if (email != null && !email.equals(employee.getEmail()) &&
            employeeRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalArgumentException(String.format(EMPLOYEE_EMAIL_EXISTS, email));
        }
        
        if (name != null) employee.setName(name);
        if (email != null) employee.setEmail(email);
        if (phone != null) employee.setPhone(phone);
        if (gender != null) employee.setGender(gender);
        if (hireDate != null) employee.setHireDate(hireDate);
        if (annualSalary != null) employee.setAnnualSalary(annualSalary);
        if (status != null) employee.setStatus(status);
        
        if (departmentId != null) {
            Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException(String.format(DEPARTMENT_NOT_FOUND, departmentId)));
            employee.setDepartment(department);
        }
        
        if (skillIds != null) {
            List<Skill> skills = validateAndGetSkills(skillIds);
            employee.getSkills().clear();
            employee.getSkills().addAll(skills);
        }
        
        Employee updated = employeeRepository.save(employee);
        log.info("Updated employee with ID: {}", updated.getId());
        
        return updated;
    }
    
    /**
     * Soft deletes an employee.
     */
    public void deleteEmployee(Long id) {
        log.debug("Soft deleting employee with ID: {}", id);
        
        Employee employee = findActiveByIdOrThrow(id);
        employee.softDelete();
        
        employeeRepository.save(employee);
        log.info("Soft deleted employee with ID: {}", id);
    }
    
    /**
     * Finds an employee by ID (including soft deleted).
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findById(Long id) {
        log.debug("Finding employee by ID: {}", id);
        return employeeRepository.findById(id);
    }
    
    /**
     * Finds active employees with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Employee> findActiveEmployees(Pageable pageable) {
        log.debug("Finding active employees with pagination: {}", pageable);
        return employeeRepository.findByDeletedFalse(pageable);
    }
    
    /**
     * Complex filtering query as required by the specification.
     * Filters employees by skill, status, department and hire date range.
     */
    @Transactional(readOnly = true)
    public Page<Employee> findByFilters(String skillName, EmployeeStatus status, 
                                       Long departmentId, LocalDate hiredFrom, 
                                       LocalDate hiredTo, Pageable pageable) {
        log.debug("Finding employees with filters - skill: {}, status: {}, department: {}, hiredFrom: {}, hiredTo: {}", 
            skillName, status, departmentId, hiredFrom, hiredTo);
        
        Specification<Employee> spec = createEmployeeSpecification(skillName, status, departmentId, hiredFrom, hiredTo);
        
        return employeeRepository.findAll(spec, pageable);
    }
    
    /**
     * Creates dynamic specification for employee filtering.
     */
    private Specification<Employee> createEmployeeSpecification(String skillName, EmployeeStatus status,
                                                               Long departmentId, LocalDate hiredFrom, 
                                                               LocalDate hiredTo) {
        return Specification.where(isNotDeleted())
            .and(hasSkill(skillName))
            .and(hasStatus(status))
            .and(belongsToDepartment(departmentId))
            .and(hiredBetween(hiredFrom, hiredTo));
    }
    
    private Specification<Employee> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("deleted"), false);
    }
    
    private Specification<Employee> hasSkill(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> 
            cb.equal(root.join("skills").get("name"), skillName.trim());
    }
    
    private Specification<Employee> hasStatus(EmployeeStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
    
    private Specification<Employee> belongsToDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId);
    }
    
    private Specification<Employee> hiredBetween(LocalDate hiredFrom, LocalDate hiredTo) {
        if (hiredFrom == null && hiredTo == null) {
            return null;
        }
        
        return (root, query, cb) -> {
            if (hiredFrom != null && hiredTo != null) {
                return cb.between(root.get("hireDate"), hiredFrom, hiredTo);
            } else if (hiredFrom != null) {
                return cb.greaterThanOrEqualTo(root.get("hireDate"), hiredFrom);
            } else {
                return cb.lessThanOrEqualTo(root.get("hireDate"), hiredTo);
            }
        };
    }
    
    /**
     * Validates and retrieves skills by IDs.
     */
    private List<Skill> validateAndGetSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.size()) {
            throw new BusinessRuleViolationException(ErrorCode.BUSINESS_RULE_VIOLATION, 
                SKILLS_NOT_FOUND);
        }
        
        return skills;
    }
    
    /**
     * Helper method to find active employee or throw exception.
     */
    private Employee findActiveByIdOrThrow(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(String.format(EMPLOYEE_NOT_FOUND, id)));
        
        if (employee.getDeleted()) {
            throw new BusinessRuleViolationException(ErrorCode.DELETED_ENTITY_OPERATION, 
                String.format(ENTITY_DELETED, "Employee", id));
        }
        
        return employee;
    }
}
