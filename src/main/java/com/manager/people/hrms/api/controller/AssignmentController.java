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

import com.manager.people.hrms.application.dto.AssignmentRequest;
import com.manager.people.hrms.application.dto.AssignmentResponse;
import com.manager.people.hrms.application.mapper.AssignmentMapper;
import com.manager.people.hrms.application.service.ProjectAssignmentService;
import com.manager.people.hrms.domain.model.EmployeeProject;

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
 * Assignment REST controller.
 * Manages employee-project assignments as a sub-resource of projects.
 * 
 * Resource Structure: /api/v1/projects/{projectId}/assignments
 * 
 * Key Features:
 * - Employee assignment to projects with role and allocation
 * - Business rule validation (100% allocation limit, active employee only)
 * - Factory + Strategy pattern integration
 * - Role-based authorization
 * 
 * Authorization Rules:
 * - ADMIN: Full assignment management + read access
 * - MANAGER: Full assignment management + read access  
 * - VIEWER: Read-only access to assignments
 */
@RestController
@RequestMapping("/api/v1/projects/{projectId}/assignments")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Project Assignments", description = "Employee-to-project assignment management with business rule validation")
@SecurityRequirement(name = "bearerAuth")
public class AssignmentController {
    
    private final ProjectAssignmentService assignmentService;
    private final AssignmentMapper assignmentMapper;
    
    /**
     * Gets all assignments for a specific project.
     * 
     * Retrieves a paginated list of employee assignments for the given project.
     * Supports sorting by any field (common: assignmentDate, role, allocationPercentage).
     * 
     * @param projectId the project ID to get assignments for
     * @param pageable pagination and sorting parameters
     * @return page of assignments for the project
     */
    @Operation(
        summary = "Get project assignments",
        description = "Retrieves all employee assignments for a specific project with pagination and sorting support."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Assignments retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class),
                examples = @ExampleObject(
                    name = "assignments-page-response",
                    summary = "Project assignments page with multiple employees",
                    value = """
                    {
                      "content": [
                        {
                          "id": {
                            "employeeId": 5,
                            "projectId": 2
                          },
                          "employee": {
                            "id": 5,
                            "name": "Ana García",
                            "email": "ana.garcia@company.com",
                            "status": "ACTIVE"
                          },
                          "project": {
                            "id": 2,
                            "name": "Mobile App Development",
                            "client": "TechCorp",
                            "status": "IN_PROGRESS"
                          },
                          "role": "DEVELOPER",
                          "allocationPercentage": 75,
                          "assignmentDate": "2024-03-15"
                        },
                        {
                          "id": {
                            "employeeId": 3,
                            "projectId": 2
                          },
                          "employee": {
                            "id": 3,
                            "name": "Carlos López",
                            "email": "carlos.lopez@company.com",
                            "status": "ACTIVE"
                          },
                          "project": {
                            "id": 2,
                            "name": "Mobile App Development",
                            "client": "TechCorp",
                            "status": "IN_PROGRESS"
                          },
                          "role": "TEAM_LEAD",
                          "allocationPercentage": 100,
                          "assignmentDate": "2024-03-10"
                        },
                        {
                          "id": {
                            "employeeId": 7,
                            "projectId": 2
                          },
                          "employee": {
                            "id": 7,
                            "name": "María Rodríguez",
                            "email": "maria.rodriguez@company.com",
                            "status": "ACTIVE"
                          },
                          "project": {
                            "id": 2,
                            "name": "Mobile App Development",
                            "client": "TechCorp",
                            "status": "IN_PROGRESS"
                          },
                          "role": "TESTER",
                          "allocationPercentage": 50,
                          "assignmentDate": "2024-03-18"
                        }
                      ],
                      "pageable": {
                        "pageNumber": 0,
                        "pageSize": 10,
                        "sort": {
                          "sorted": true,
                          "unsorted": false
                        }
                      },
                      "totalElements": 3,
                      "totalPages": 1,
                      "size": 10,
                      "number": 0,
                      "first": true,
                      "last": true,
                      "numberOfElements": 3,
                      "empty": false
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public Page<AssignmentResponse> getProjectAssignments(
            @Parameter(description = "Project unique identifier", example = "2")
            @PathVariable Long projectId,
            @Parameter(
                description = "Pagination and sorting parameters",
                examples = {
                    @ExampleObject(name = "default", value = "page=0&size=10"),
                    @ExampleObject(name = "sorted-by-date", value = "page=0&size=10&sort=assignmentDate,desc"),
                    @ExampleObject(name = "sorted-by-allocation", value = "sort=allocationPercentage,desc")
                }
            )
            @PageableDefault(size = 10, sort = "assignmentDate") Pageable pageable) {
        
        log.info("Getting assignments for project {} with pagination: {}", projectId, pageable);
        
        Page<EmployeeProject> assignments = assignmentService.getProjectAssignments(projectId, pageable);
        
        return assignments.map(assignmentMapper::toResponse);
    }
    
    /**
     * Assigns an employee to a project.
     * 
     * Creates a new employee-project assignment with specified role and allocation.
     * Validates business rules:
     * - Employee must be ACTIVE
     * - Project must be active
     * - Allocation sum cannot exceed 100% for overlapping date ranges
     * 
     * @param projectId the project ID to assign employee to
     * @param request assignment details (employeeId, role, allocation, date)
     * @return created assignment with Location header
     */
    @Operation(
        summary = "Assign employee to project",
        description = """
            Creates a new employee-to-project assignment with role and allocation percentage.
            
            **Business Rules Validated:**
            - Employee must be ACTIVE to be assigned
            - Project must be active (not deleted or closed)
            - Total allocation per employee cannot exceed 100% across overlapping time periods
            - Assignment date defaults to current date if not provided
            
            **Allocation Management:**
            - Allocation percentage must be between 0 and 100
            - System tracks and validates total allocation across all active assignments
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Employee assigned to project successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AssignmentResponse.class),
                examples = @ExampleObject(
                    name = "successful-assignment",
                    summary = "Successful assignment creation",
                    value = """
                    {
                      "id": {
                        "employeeId": 5,
                        "projectId": 2
                      },
                      "employee": {
                        "id": 5,
                        "name": "Ana García",
                        "email": "ana.garcia@company.com",
                        "status": "ACTIVE"
                      },
                      "project": {
                        "id": 2,
                        "name": "Mobile App Development",
                        "client": "TechCorp",
                        "status": "IN_PROGRESS"
                      },
                      "role": "DEVELOPER",
                      "allocationPercentage": 75,
                      "assignmentDate": "2024-03-20",
                      "createdAt": "2024-03-20T14:15:00",
                      "createdBy": "manager1"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "422",
            description = "Business rule violation",
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "inactive-employee",
                        summary = "Cannot assign inactive employee",
                        value = """
                        {
                          "timestamp": "2024-03-20T14:15:00",
                          "status": 422,
                          "error": "Unprocessable Entity",
                          "errorCode": "INACTIVE_EMPLOYEE_ASSIGNMENT",
                          "message": "Cannot assign inactive employee (ID: 5) to project",
                          "path": "/api/v1/projects/2/assignments",
                          "traceId": "a1b2c3d4-e5f6-7890"
                        }
                        """
                    ),
                    @ExampleObject(
                        name = "allocation-exceeded",
                        summary = "Allocation limit exceeded",
                        value = """
                        {
                          "timestamp": "2024-03-20T14:15:00",
                          "status": 422,
                          "error": "Unprocessable Entity",
                          "errorCode": "ALLOCATION_LIMIT_EXCEEDED",
                          "message": "Employee allocation would exceed 100%. Current: 50%, New: 75%, Total: 125%",
                          "path": "/api/v1/projects/2/assignments",
                          "traceId": "b2c3d4e5-f6g7-8901"
                        }
                        """
                    )
                }
            )
        ),
        @ApiResponse(responseCode = "404", description = "Employee or project not found"),
        @ApiResponse(responseCode = "409", description = "Employee already assigned to this project"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin or Manager role required")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<AssignmentResponse> assignEmployee(
            @Parameter(description = "Project unique identifier", example = "2")
            @PathVariable Long projectId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Assignment details for employee-to-project assignment",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AssignmentRequest.Create.class),
                    examples = {
                        @ExampleObject(
                            name = "developer-assignment",
                            summary = "Assign developer with 75% allocation",
                            value = """
                            {
                              "employeeId": 5,
                              "role": "DEVELOPER",
                              "allocationPercentage": 75,
                              "assignmentDate": "2024-03-20"
                            }
                            """
                        ),
                        @ExampleObject(
                            name = "team-lead-assignment",
                            summary = "Assign team lead with 100% allocation",
                            value = """
                            {
                              "employeeId": 3,
                              "role": "TEAM_LEAD",
                              "allocationPercentage": 100,
                              "assignmentDate": "2024-03-15"
                            }
                            """
                        ),
                        @ExampleObject(
                            name = "part-time-assignment",
                            summary = "Assign analyst with 50% allocation",
                            value = """
                            {
                              "employeeId": 7,
                              "role": "ANALYST",
                              "allocationPercentage": 50
                            }
                            """
                        )
                    }
                )
            )
            @Valid @RequestBody AssignmentRequest.Create request) {
        
        log.info("Assigning employee {} to project {} with role {} and {}% allocation", 
            request.employeeId(), projectId, request.role(), request.allocationPercentage());
        
        EmployeeProject assignment = assignmentService.assignEmployeeToProject(
            request.employeeId(),
            projectId,
            request.role(),
            request.allocationPercentage(),
            request.assignmentDate()
        );
        
        AssignmentResponse response = assignmentMapper.toResponse(assignment);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{employeeId}")
            .buildAndExpand(request.employeeId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }
    
    /**
     * Updates an existing assignment.
     * 
     * Updates role, allocation percentage, or assignment date for an existing assignment.
     * Re-validates all business rules after update.
     * 
     * @param projectId the project ID
     * @param employeeId the employee ID
     * @param request updated assignment details
     * @return updated assignment
     */
    @Operation(
        summary = "Update assignment",
        description = "Updates an existing employee-to-project assignment. Re-validates all business rules after update."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Assignment updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AssignmentResponse.class),
                examples = @ExampleObject(
                    name = "updated-assignment-response",
                    summary = "Assignment updated with new allocation percentage",
                    value = """
                    {
                      "id": {
                        "employeeId": 5,
                        "projectId": 2
                      },
                      "employee": {
                        "id": 5,
                        "name": "Ana García",
                        "email": "ana.garcia@company.com",
                        "status": "ACTIVE"
                      },
                      "project": {
                        "id": 2,
                        "name": "Mobile App Development",
                        "client": "TechCorp",
                        "status": "IN_PROGRESS"
                      },
                      "role": "SENIOR_DEVELOPER",
                      "allocationPercentage": 90,
                      "assignmentDate": "2024-03-15",
                      "createdAt": "2024-03-15T10:30:00",
                      "updatedAt": "2024-03-20T16:45:00",
                      "createdBy": "manager1",
                      "updatedBy": "admin"
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Assignment not found"),
        @ApiResponse(responseCode = "422", description = "Business rule violation after update"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<AssignmentResponse> updateAssignment(
            @Parameter(description = "Project unique identifier", example = "2")
            @PathVariable Long projectId,
            @Parameter(description = "Employee unique identifier", example = "5")
            @PathVariable Long employeeId,
            @Valid @RequestBody AssignmentRequest.Update request) {
        
        log.info("Updating assignment for employee {} in project {}", employeeId, projectId);
        
        EmployeeProject updated = assignmentService.updateAssignment(
            employeeId,
            projectId,
            request.role(),
            request.allocationPercentage(),
            request.assignmentDate()
        );
        
        AssignmentResponse response = assignmentMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Removes an employee from a project.
     * 
     * Deletes the employee-project assignment.
     * This frees up the allocation percentage for the employee.
     * 
     * @param projectId the project ID
     * @param employeeId the employee ID to remove
     * @return no content response
     */
    @Operation(
        summary = "Remove employee from project",
        description = "Removes an employee from a project by deleting the assignment. This frees up the allocation percentage for the employee."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204", 
            description = "Employee removed from project successfully. No content returned."
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Assignment not found - Employee was not assigned to this project",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "assignment-not-found",
                    summary = "Assignment does not exist",
                    value = """
                    {
                      "timestamp": "2024-03-20T16:45:00",
                      "status": 404,
                      "error": "Not Found",
                      "message": "No assignment found for employee 5 and project 2",
                      "path": "/api/v1/projects/2/assignments/5",
                      "traceId": "c3d4e5f6-g7h8-9012"
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin or Manager role required")
    })
    @DeleteMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> removeEmployee(
            @Parameter(description = "Project unique identifier", example = "2")
            @PathVariable Long projectId,
            @Parameter(description = "Employee unique identifier to remove", example = "5")
            @PathVariable Long employeeId) {
        
        log.info("Removing employee {} from project {}", employeeId, projectId);
        
        assignmentService.removeEmployeeFromProject(employeeId, projectId);
        return ResponseEntity.noContent().build();
    }
}
