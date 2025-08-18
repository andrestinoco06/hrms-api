package com.manager.people.hrms.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.manager.people.hrms.application.dto.ProjectRequest;
import com.manager.people.hrms.application.dto.ProjectResponse;
import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectStatus;

/**
 * Project mapper using MapStruct.
 */
@Mapper(componentModel = "spring")
public interface ProjectMapper {
    
    ProjectMapper INSTANCE = Mappers.getMapper(ProjectMapper.class);
    
    /**
     * Maps Project entity to response DTO.
     */
    ProjectResponse toResponse(Project project);
    
    /**
     * Maps create request to Project entity.
     */
    default Project toEntity(ProjectRequest.Create request) {
        if (request == null) {
            return null;
        }
        
        Project project = new Project();
        project.setName(request.name());
        project.setClient(request.client());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setStatus(request.status() != null ? request.status() : ProjectStatus.PLANNED);
        project.setDeleted(false);
        
        return project;
    }
    
    /**
     * Updates existing Project entity with update request.
     */
    default void updateEntity(Project project, ProjectRequest.Update request) {
        if (request == null || project == null) {
            return;
        }
        
        if (request.name() != null) {
            project.setName(request.name());
        }
        if (request.client() != null) {
            project.setClient(request.client());
        }
        if (request.startDate() != null) {
            project.setStartDate(request.startDate());
        }
        if (request.endDate() != null) {
            project.setEndDate(request.endDate());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }
    }
}
