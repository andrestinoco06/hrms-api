package com.manager.people.hrms.api.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.manager.people.hrms.application.dto.DepartmentRequest;
import com.manager.people.hrms.application.dto.DepartmentResponse;
import com.manager.people.hrms.application.mapper.DepartmentMapper;
import com.manager.people.hrms.application.service.DepartmentService;
import com.manager.people.hrms.domain.model.Department;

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
 * Department REST controller.
 * Provides CRUD operations for departments with role-based authorization.
 * 
 * Authorization Rules:
 * - ADMIN: Full CRUD access
 * - MANAGER: Read and Update only
 * - VIEWER: Read only
 */
@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Departments", description = "Department management operations. Only ADMIN can create/delete departments.")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {
    
    private final DepartmentService departmentService;
    private final DepartmentMapper departmentMapper;
    
    /**
     * Retrieves all departments with pagination and sorting.
     */
    @Operation(
        summary = "Get all departments",
        description = "Retrieves a paginated list of all departments. Supports sorting by any field."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Departments retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class),
                examples = @ExampleObject(
                    name = "departments-page-response",
                    summary = "Departments page with multiple departments",
                    value = """
                    {
                      \"content\": [
                        { \"id\": 1, \"name\": \"Engineering\", \"location\": \"HQ\", \"phone\": \"123456789\", \"active\": true },
                        { \"id\": 2, \"name\": \"Human Resources\", \"location\": \"HQ\", \"phone\": \"987654321\", \"active\": true }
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
    public ResponseEntity<Page<DepartmentResponse>> findAll(
            @Parameter(description = "Pagination and sorting parameters", examples = {
                @ExampleObject(name = "default", value = "page=0&size=20"),
                @ExampleObject(name = "sorted", value = "page=0&size=10&sort=name,asc")
            })
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        
        log.debug("Fetching departments with pagination: {}", pageable);
        
        Page<Department> departments = departmentService.findAll(pageable);
        Page<DepartmentResponse> response = departments.map(departmentMapper::toResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves a specific department by ID.
     */
    @Operation(
        summary = "Get department by ID",
        description = "Retrieves a specific department by its unique identifier."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Department found and returned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = DepartmentResponse.class),
                examples = @ExampleObject(
                    name = "department-detail",
                    summary = "Department details",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Engineering\",
                      \"location\": \"HQ\",
                      \"phone\": \"123456789\",
                      \"active\": true
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Department not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Department not found with ID: 99\",
                      \"path\": \"/api/v1/departments/99\",
                      \"traceId\": \"a1b2c3d4-e5f6-7890\"
                    }
                    """
                )
            )
        )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public ResponseEntity<DepartmentResponse> findById(
            @Parameter(description = "Department unique identifier", example = "1")
            @PathVariable Long id) {
        log.debug("Fetching department with ID: {}", id);
        
        return departmentService.findById(id)
            .map(departmentMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Creates a new department.
     * Only ADMIN users can create departments.
     */
    @Operation(
        summary = "Create new department",
        description = "Creates a new department. Only ADMIN users can perform this operation. Department names must be unique."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Department created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = DepartmentResponse.class),
                examples = @ExampleObject(
                    name = "created-department",
                    value = """
                    {
                      \"id\": 3,
                      \"name\": \"Marketing\",
                      \"location\": \"HQ\",
                      \"phone\": \"555123456\",
                      \"active\": true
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
                      \"path\": \"/api/v1/departments\",
                      \"details\": [
                        { \"field\": \"name\", \"rejectedValue\": \"\", \"message\": \"Department name cannot be blank\" }
                      ]
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflict - Department name already exists",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 409,
                      \"error\": \"Conflict\",
                      \"message\": \"Department with name 'Engineering' already exists\",
                      \"path\": \"/api/v1/departments\"
                    }
                    """
                )
            )
        )
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Department creation data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = DepartmentRequest.Create.class),
                    examples = @ExampleObject(
                        name = "create-department",
                        summary = "Create Marketing department",
                        value = """
                        {
                          \"name\": \"Marketing\",
                          \"location\": \"HQ\",
                          \"phone\": \"555123456\",
                          \"active\": true
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody DepartmentRequest.Create request) {
        
        log.info("Creating new department: {}", request.name());
        
        Department created = departmentService.createDepartment(
            request.name(),
            request.location(),
            request.phone(),
            request.active()
        );
        
        DepartmentResponse response = departmentMapper.toResponse(created);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }
    
    /**
     * Updates an existing department.
     * ADMIN and MANAGER users can update departments.
     */
    @Operation(
        summary = "Update department",
        description = "Updates an existing department. ADMIN and MANAGER users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Department updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = DepartmentResponse.class),
                examples = @ExampleObject(
                    name = "updated-department",
                    summary = "Department updated to new name/location",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Engineering & Technology\",
                      \"location\": \"HQ\",
                      \"phone\": \"123456789\",
                      \"active\": true
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "409", description = "Department name already exists")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DepartmentResponse> update(
            @Parameter(description = "Department unique identifier", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Department update data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = DepartmentRequest.Update.class),
                    examples = @ExampleObject(
                        name = "update-department",
                        summary = "Update department to Engineering & Technology",
                        value = """
                        {
                          \"name\": \"Engineering & Technology\",
                          \"location\": \"HQ\",
                          \"phone\": \"123456789\",
                          \"active\": true
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody DepartmentRequest.Update request) {
        
        log.info("Updating department with ID: {}", id);
        
        Department updated = departmentService.updateDepartment(
            id,
            request.name(),
            request.location(),
            request.phone(),
            request.active()
        );
        
        DepartmentResponse response = departmentMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a department.
     * Only ADMIN users can delete departments.
     */
    @Operation(
        summary = "Delete department",
        description = "Deletes a department by its unique identifier. Only ADMIN users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Department deleted successfully. No content returned."),
        @ApiResponse(
            responseCode = "404",
            description = "Department not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Department not found with ID: 99\",
                      \"path\": \"/api/v1/departments/99\",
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
            @Parameter(description = "Department unique identifier", example = "1")
            @PathVariable Long id) {
        log.info("Deleting department with ID: {}", id);
        
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
