package com.manager.people.hrms.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.manager.people.hrms.application.dto.DepartmentRequest;
import com.manager.people.hrms.application.dto.DepartmentResponse;
import com.manager.people.hrms.domain.model.Department;

/**
 * Department mapper using MapStruct.
 * Professional mapping configuration with custom behaviors.
 */
@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    
    DepartmentMapper INSTANCE = Mappers.getMapper(DepartmentMapper.class);
    
    /**
     * Maps Department entity to response DTO.
     * All fields are mapped automatically by name.
     */
    DepartmentResponse toResponse(Department department);
    
    /**
     * Maps create request to Department entity.
     * Sets default active=true if not provided.
     */
    default Department toEntity(DepartmentRequest.Create request) {
        if (request == null) {
            return null;
        }
        
        Department department = new Department();
        department.setName(request.name());
        department.setLocation(request.location());
        department.setPhone(request.phone());
        department.setActive(request.active() != null ? request.active() : true);
        
        return department;
    }
    
    /**
     * Updates existing Department entity with update request.
     * Only non-null values are mapped (partial update support).
     */
    default void updateEntity(Department department, DepartmentRequest.Update request) {
        if (request == null || department == null) {
            return;
        }
        
        if (request.name() != null) {
            department.setName(request.name());
        }
        if (request.location() != null) {
            department.setLocation(request.location());
        }
        if (request.phone() != null) {
            department.setPhone(request.phone());
        }
        if (request.active() != null) {
            department.setActive(request.active());
        }
    }
}
