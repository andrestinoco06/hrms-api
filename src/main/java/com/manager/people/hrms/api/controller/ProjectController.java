package com.manager.people.hrms.api.controller;

import java.net.URI;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.manager.people.hrms.application.dto.ProjectRequest;
import com.manager.people.hrms.application.dto.ProjectResponse;
import com.manager.people.hrms.application.mapper.ProjectMapper;
import com.manager.people.hrms.application.service.ProjectService;
import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Project REST controller.
 * Provides comprehensive project management with advanced filtering.
 * 
 * Key Features:
 * - Advanced filtering by client, status, date ranges
 * - Soft delete support
 * - Role-based authorization
 * - Date range validation
 * 
 * Authorization Rules:
 * - ADMIN: Full access including soft delete
 * - MANAGER: CRUD operations (no hard delete)
 * - VIEWER: Read only
 */
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Projects", description = "Project management with client tracking, status management, and date validation. Only ADMIN can soft delete projects.")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {
    
    private final ProjectService projectService;
    private final ProjectMapper projectMapper;
    
    /**
     * Retrieves projects with advanced filtering capabilities.
     */
    @Operation(
        summary = "Search projects with filters",
        description = "Advanced project search supporting multiple filters and pagination. Supports filtering by client, status, and date ranges."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Projects retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class),
                examples = @ExampleObject(
                    name = "projects-page-response",
                    summary = "Projects page with multiple projects",
                    value = """
                    {
                      \"content\": [
                        {
                          \"id\": 1,
                          \"name\": \"HRMS Platform\",
                          \"client\": \"ACME Corp\",
                          \"status\": \"IN_PROGRESS\",
                          \"startDate\": \"2024-01-10\",
                          \"endDate\": \"2024-12-31\"
                        },
                        {
                          \"id\": 2,
                          \"name\": \"Mobile App Development\",
                          \"client\": \"TechCorp\",
                          \"status\": \"PLANNED\",
                          \"startDate\": \"2024-06-01\",
                          \"endDate\": \"2024-11-30\"
                        }
                      ],
                      \"pageable\": { \"pageNumber\": 0, \"pageSize\": 20 },
                      \"totalElements\": 2,
                      \"totalPages\": 1,
                      \"size\": 20,
                      \"number\": 0,
                      \"first\": true,
                      \"last\": true,
                      \"numberOfElements\": 2,
                      \"empty\": false
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public ResponseEntity<Page<ProjectResponse>> findProjects(
            @Parameter(description = "Client name filter", example = "ACME Corp")
            @RequestParam(required = false) String client,
            @Parameter(description = "Project status filter", example = "IN_PROGRESS")
            @RequestParam(required = false) ProjectStatus status,
            @Parameter(description = "Project start date from", example = "2024-01-01")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startFrom,
            @Parameter(description = "Project end date to", example = "2024-12-31")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTo,
            @Parameter(description = "Pagination and sorting parameters", examples = {
                @ExampleObject(name = "default", value = "page=0&size=20"),
                @ExampleObject(name = "sorted", value = "page=0&size=10&sort=name,asc")
            })
            @PageableDefault(size = 20, sort = "startDate") Pageable pageable) {
        
        log.debug("Fetching projects with filters - client: {}, status: {}, startFrom: {}, endTo: {}", 
            client, status, startFrom, endTo);
        
        Page<Project> projects;
        
        if (client != null || status != null || startFrom != null || endTo != null) {
            projects = projectService.findByFilters(client, status, startFrom, endTo, pageable);
        } else {
            projects = projectService.findActiveProjects(pageable);
        }
        
        Page<ProjectResponse> response = projects.map(projectMapper::toResponse);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves a specific project by ID.
     */
    @Operation(
        summary = "Get project by ID",
        description = "Retrieves a specific project by its unique identifier."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Project found and returned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProjectResponse.class),
                examples = @ExampleObject(
                    name = "project-detail",
                    summary = "Project details",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"HRMS Platform\",
                      \"client\": \"ACME Corp\",
                      \"status\": \"IN_PROGRESS\",
                      \"startDate\": \"2024-01-10\",
                      \"endDate\": \"2024-12-31\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Project not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Project not found with ID: 99\",
                      \"path\": \"/api/v1/projects/99\",
                      \"traceId\": \"a1b2c3d4-e5f6-7890\"
                    }
                    """
                )
            )
        )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public ResponseEntity<ProjectResponse> findById(
            @Parameter(description = "Project unique identifier", example = "1")
            @PathVariable Long id) {
        log.debug("Fetching project with ID: {}", id);
        
        return projectService.findById(id)
            .map(projectMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Creates a new project.
     * ADMIN and MANAGER users can create projects.
     */
    @Operation(
        summary = "Create new project",
        description = "Creates a new project. ADMIN and MANAGER users can perform this operation. Project names must be unique."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Project created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProjectResponse.class),
                examples = @ExampleObject(
                    name = "created-project",
                    value = """
                    {
                      \"id\": 3,
                      \"name\": \"API Redesign\",
                      \"client\": \"InMind Latam\",
                      \"status\": \"PLANNED\",
                      \"startDate\": \"2024-07-01\",
                      \"endDate\": \"2024-12-31\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input - Validation failed",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 400,
                      \"error\": \"Bad Request\",
                      \"message\": \"Validation failed\",
                      \"path\": \"/api/v1/projects\",
                      \"details\": [
                        { \"field\": \"name\", \"rejectedValue\": \"\", \"message\": \"Project name cannot be blank\" }
                      ]
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflict - Project name already exists",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 409,
                      \"error\": \"Conflict\",
                      \"message\": \"Project with name 'HRMS Platform' already exists\",
                      \"path\": \"/api/v1/projects\"
                    }
                    """
                )
            )
        )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Project creation data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ProjectRequest.Create.class),
                    examples = @ExampleObject(
                        name = "create-project",
                        summary = "Create API Redesign project",
                        value = """
                        {
                          \"name\": \"API Redesign\",
                          \"client\": \"InMind Latam\",
                          \"status\": \"PLANNED\",
                          \"startDate\": \"2024-07-01\",
                          \"endDate\": \"2024-12-31\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody ProjectRequest.Create request) {
        
        log.info("Creating new project: {} for client: {}", request.name(), request.client());
        
        Project created = projectService.createProject(
            request.name(),
            request.client(),
            request.startDate(),
            request.endDate(),
            request.status()
        );
        
        ProjectResponse response = projectMapper.toResponse(created);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }
    
    /**
     * Updates an existing project.
     * ADMIN and MANAGER users can update projects.
     */
    @Operation(
        summary = "Update project",
        description = "Updates an existing project. ADMIN and MANAGER users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Project updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProjectResponse.class),
                examples = @ExampleObject(
                    name = "updated-project",
                    summary = "Project updated to new client and dates",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"HRMS Platform\",
                      \"client\": \"ACME Corp\",
                      \"status\": \"IN_PROGRESS\",
                      \"startDate\": \"2024-01-10\",
                      \"endDate\": \"2024-12-31\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "409", description = "Project name already exists")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectResponse> update(
            @Parameter(description = "Project unique identifier", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Project update data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ProjectRequest.Update.class),
                    examples = @ExampleObject(
                        name = "update-project",
                        summary = "Update project to new client and dates",
                        value = """
                        {
                          \"name\": \"HRMS Platform\",
                          \"client\": \"ACME Corp\",
                          \"status\": \"IN_PROGRESS\",
                          \"startDate\": \"2024-01-10\",
                          \"endDate\": \"2024-12-31\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody ProjectRequest.Update request) {
        
        log.info("Updating project with ID: {}", id);
        
        Project updated = projectService.updateProject(
            id,
            request.name(),
            request.client(),
            request.startDate(),
            request.endDate(),
            request.status()
        );
        
        ProjectResponse response = projectMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Soft deletes a project.
     * Only ADMIN users can soft delete projects.
     * 
     * This operation marks the project as deleted without removing from database.
     */
    @Operation(
        summary = "Soft delete project",
        description = "Soft deletes a project by its unique identifier. Only ADMIN users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Project soft deleted successfully. No content returned."),
        @ApiResponse(
            responseCode = "404",
            description = "Project not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Project not found with ID: 99\",
                      \"path\": \"/api/v1/projects/99\",
                      \"traceId\": \"a1b2c3d4-e5f6-7890\"
                    }
                    """
                )
            )
        )
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Project unique identifier", example = "1")
            @PathVariable Long id) {
        log.info("Soft deleting project with ID: {}", id);
        
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
