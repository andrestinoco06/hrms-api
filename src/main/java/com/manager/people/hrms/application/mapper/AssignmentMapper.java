package com.manager.people.hrms.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import com.manager.people.hrms.application.dto.AssignmentResponse;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.model.Project;

/**
 * Assignment mapper using MapStruct.
 * Demonstrates complex nested object mapping with custom methods.
 */
@Mapper(componentModel = "spring")
public interface AssignmentMapper {
    
    AssignmentMapper INSTANCE = Mappers.getMapper(AssignmentMapper.class);
    
    /**
     * Maps EmployeeProject entity to response DTO.
     * Uses custom mapping methods for nested summaries.
     */
    @Mapping(target = "employee", qualifiedByName = "toEmployeeSummary")
    @Mapping(target = "project", qualifiedByName = "toProjectSummary")
    AssignmentResponse toResponse(EmployeeProject employeeProject);
    
    /**
     * Custom mapping method for Employee to EmployeeSummary.
     */
    @Named("toEmployeeSummary")
    default AssignmentResponse.EmployeeSummary toEmployeeSummary(Employee employee) {
        if (employee == null) {
            return null;
        }
        
        return new AssignmentResponse.EmployeeSummary(
            employee.getId(),
            employee.getName(),
            employee.getEmail(),
            employee.getStatus().name()
        );
    }
    
    /**
     * Custom mapping method for Project to ProjectSummary.
     */
    @Named("toProjectSummary")
    default AssignmentResponse.ProjectSummary toProjectSummary(Project project) {
        if (project == null) {
            return null;
        }
        
        return new AssignmentResponse.ProjectSummary(
            project.getId(),
            project.getName(),
            project.getClient(),
            project.getStatus().name()
        );
    }
}
