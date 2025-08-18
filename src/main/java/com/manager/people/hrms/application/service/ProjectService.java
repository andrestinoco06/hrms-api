package com.manager.people.hrms.application.service;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectStatus;
import com.manager.people.hrms.domain.repository.ProjectRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.EntityNotFoundException;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.manager.people.hrms.shared.exception.ErrorMessages.*;

/**
 * Project service for CRUD operations, soft delete and complex queries.
 * Applies SRP - handles all project-related operations including filtering.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    
    /**
     * Creates a new project.
     */
    public Project createProject(String name, String client, LocalDate startDate, 
                               LocalDate endDate, ProjectStatus status) {
        log.debug("Creating project with name: {}", name);
        
        if (projectRepository.existsByName(name)) {
            throw new UniqueConstraintViolationException(ErrorCode.NAME_ALREADY_EXISTS, 
                String.format(PROJECT_NAME_EXISTS, name));
        }
        
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessRuleViolationException(ErrorCode.INVALID_DATE_RANGE, 
                INVALID_DATE_RANGE);
        }
        
        Project project = Project.builder()
            .name(name)
            .client(client)
            .startDate(startDate)
            .endDate(endDate)
            .status(status != null ? status : ProjectStatus.PLANNED)
            .deleted(false)
            .build();
        
        project.validateDateRange();
        
        Project saved = projectRepository.save(project);
        log.info("Created project with ID: {} and name: {}", saved.getId(), saved.getName());
        
        return saved;
    }
    
    /**
     * Updates an existing project.
     */
    public Project updateProject(Long id, String name, String client, LocalDate startDate,
                               LocalDate endDate, ProjectStatus status) {
        log.debug("Updating project with ID: {}", id);
        
        Project project = findActiveByIdOrThrow(id);
        
        if (name != null && !name.equals(project.getName()) &&
            projectRepository.existsByNameAndIdNot(name, id)) {
            throw new IllegalArgumentException(String.format(PROJECT_NAME_EXISTS, name));
        }
        
        if (name != null) project.setName(name);
        if (client != null) project.setClient(client);
        if (startDate != null) project.setStartDate(startDate);
        if (endDate != null) project.setEndDate(endDate);
        if (status != null) project.setStatus(status);
        
        project.validateDateRange();
        
        Project updated = projectRepository.save(project);
        log.info("Updated project with ID: {}", updated.getId());
        
        return updated;
    }
    
    /**
     * Soft deletes a project.
     */
    public void deleteProject(Long id) {
        log.debug("Soft deleting project with ID: {}", id);
        
        Project project = findActiveByIdOrThrow(id);
        project.softDelete();
        
        projectRepository.save(project);
        log.info("Soft deleted project with ID: {}", id);
    }
    
    /**
     * Finds a project by ID (including soft deleted).
     */
    @Transactional(readOnly = true)
    public Optional<Project> findById(Long id) {
        log.debug("Finding project by ID: {}", id);
        return projectRepository.findById(id);
    }
    
    /**
     * Finds active projects with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Project> findActiveProjects(Pageable pageable) {
        log.debug("Finding active projects with pagination: {}", pageable);
        return projectRepository.findByDeletedFalse(pageable);
    }
    
    /**
     * Complex filtering query as required by the specification.
     * Filters projects by client, status and date range.
     */
    @Transactional(readOnly = true)
    public Page<Project> findByFilters(String client, ProjectStatus status, 
                                     LocalDate startFrom, LocalDate endTo, 
                                     Pageable pageable) {
        log.debug("Finding projects with filters - client: {}, status: {}, startFrom: {}, endTo: {}", 
            client, status, startFrom, endTo);
        
        Specification<Project> spec = createProjectSpecification(client, status, startFrom, endTo);
        
        return projectRepository.findAll(spec, pageable);
    }
    
    /**
     * Creates dynamic specification for project filtering.
     */
    private Specification<Project> createProjectSpecification(String client, ProjectStatus status,
                                                             LocalDate startFrom, LocalDate endTo) {
        return Specification.where(isNotDeleted())
            .and(hasClient(client))
            .and(hasStatus(status))
            .and(startsAfter(startFrom))
            .and(endsBefore(endTo));
    }
    
    private Specification<Project> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("deleted"), false);
    }
    
    private Specification<Project> hasClient(String client) {
        if (client == null || client.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> 
            cb.like(cb.lower(root.get("client")), "%" + client.trim().toLowerCase() + "%");
    }
    
    private Specification<Project> hasStatus(ProjectStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
    
    private Specification<Project> startsAfter(LocalDate startFrom) {
        if (startFrom == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startDate"), startFrom);
    }
    
    private Specification<Project> endsBefore(LocalDate endTo) {
        if (endTo == null) {
            return null;
        }
        return (root, query, cb) -> {
            return cb.and(
                cb.isNotNull(root.get("endDate")),
                cb.lessThanOrEqualTo(root.get("endDate"), endTo)
            );
        };
    }
    
    /**
     * Helper method to find active project or throw exception.
     */
    private Project findActiveByIdOrThrow(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(String.format(PROJECT_NOT_FOUND, id)));
        
        if (project.getDeleted()) {
            throw new BusinessRuleViolationException(ErrorCode.DELETED_ENTITY_OPERATION, 
                String.format(ENTITY_DELETED, "Project", id));
        }
        
        return project;
    }
}
