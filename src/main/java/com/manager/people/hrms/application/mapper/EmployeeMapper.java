package com.manager.people.hrms.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import com.manager.people.hrms.application.dto.EmployeeRequest;
import com.manager.people.hrms.application.dto.EmployeeResponse;
import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeStatus;
import com.manager.people.hrms.domain.model.Skill;

/**
 * Employee mapper using MapStruct.
 * Demonstrates advanced MapStruct features: nested mappings, custom methods, and complex transformations.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    
    EmployeeMapper INSTANCE = Mappers.getMapper(EmployeeMapper.class);
    
    /**
     * Maps Employee entity to response DTO.
     * Uses custom mapping methods for nested objects.
     */
    @Mapping(target = "department", qualifiedByName = "toDepartmentSummary")
    @Mapping(target = "skills", qualifiedByName = "toSkillSummaryList")
    EmployeeResponse toResponse(Employee employee);
    
    /**
     * Maps create request to Employee entity.
     * Department and skills are handled separately in service layer.
     */
    default Employee toEntity(EmployeeRequest.Create request) {
        if (request == null) {
            return null;
        }
        
        Employee employee = new Employee();
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setPhone(request.phone());
        employee.setGender(request.gender());
        employee.setStatus(EmployeeStatus.ACTIVE);  // Default status
        employee.setHireDate(request.hireDate());
        employee.setAnnualSalary(request.annualSalary());
        employee.setDeleted(false);
        
        return employee;
    }
    
    /**
     * Updates existing Employee entity with update request.
     * Supports partial updates with sophisticated null handling.
     */
    default void updateEntity(Employee employee, EmployeeRequest.Update request) {
        if (request == null || employee == null) {
            return;
        }
        
        if (request.name() != null) {
            employee.setName(request.name());
        }
        if (request.email() != null) {
            employee.setEmail(request.email());
        }
        if (request.phone() != null) {
            employee.setPhone(request.phone());
        }
        if (request.gender() != null) {
            employee.setGender(request.gender());
        }
        if (request.hireDate() != null) {
            employee.setHireDate(request.hireDate());
        }
        if (request.annualSalary() != null) {
            employee.setAnnualSalary(request.annualSalary());
        }
        if (request.status() != null) {
            employee.setStatus(request.status());
        }
    }
    
    /**
     * Custom mapping method for Department to DepartmentSummary.
     * Demonstrates @Named annotation for specific mapping scenarios.
     */
    @Named("toDepartmentSummary")
    default EmployeeResponse.DepartmentSummary toDepartmentSummary(Department department) {
        if (department == null) {
            return null;
        }
        
        return new EmployeeResponse.DepartmentSummary(
            department.getId(),
            department.getName(),
            department.getLocation()
        );
    }
    
    /**
     * Custom mapping method for Skills to SkillSummaryList.
     * Shows how to handle collections with custom logic.
     */
    @Named("toSkillSummaryList")
    default List<EmployeeResponse.SkillSummary> toSkillSummaryList(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        
        return skills.stream()
            .map(skill -> new EmployeeResponse.SkillSummary(
                skill.getId(),
                skill.getName(),
                skill.getCategory().name()
            ))
            .toList();
    }
    
    /**
     * Maps a single Skill to SkillSummary.
     * Helper method for the collection mapping.
     */
    @Named("toSkillSummary")
    default EmployeeResponse.SkillSummary toSkillSummary(Skill skill) {
        if (skill == null) {
            return null;
        }
        
        return new EmployeeResponse.SkillSummary(
            skill.getId(),
            skill.getName(),
            skill.getCategory().name()
        );
    }
}
