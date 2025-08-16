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

import com.manager.people.hrms.application.dto.EmployeeRequest;
import com.manager.people.hrms.application.dto.EmployeeResponse;
import com.manager.people.hrms.application.mapper.EmployeeMapper;
import com.manager.people.hrms.application.service.EmployeeService;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeStatus;
import static com.manager.people.hrms.shared.exception.ErrorMessages.INVALID_EMPLOYEE_STATUS;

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
 * Employee REST controller.
 * Provides comprehensive employee management with advanced filtering capabilities.
 * 
 * Key Features:
 * - Advanced filtering by skill, status, department, hire date range
 * - Soft delete support
 * - Role-based authorization
 * - Pagination and sorting
 * 
 * Authorization Rules:
 * - ADMIN: Full access including soft delete
 * - MANAGER: CRUD operations (no hard delete)
 * - VIEWER: Read only
 */
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Employees", description = "Employee management with soft delete, status tracking, and skill assignments. Supports advanced filtering by status, department, skills, and hire date ranges.")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;
    
    /**
     * Retrieves employees with advanced filtering capabilities.
     */
    @Operation(
        summary = "Search employees with filters",
        description = "Advanced employee search supporting multiple filters and pagination. All filters are optional and can be combined."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Employees retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class),
                examples = @ExampleObject(
                    name = "employees-page-response",
                    summary = "Employees page with multiple employees",
                    value = """
                    {
                      \"content\": [
                        {
                          \"id\": 1,
                          \"name\": \"Ana García\",
                          \"email\": \"ana.garcia@company.com\",
                          \"status\": \"ACTIVE\",
                          \"department\": { \"id\": 1, \"name\": \"Engineering\" },
                          \"skills\": [ { \"id\": 1, \"name\": \"Java\" } ],
                          \"hireDate\": \"2024-01-15\"
                        },
                        {
                          \"id\": 2,
                          \"name\": \"Carlos López\",
                          \"email\": \"carlos.lopez@company.com\",
                          \"status\": \"INACTIVE\",
                          \"department\": { \"id\": 2, \"name\": \"Human Resources\" },
                          \"skills\": [ { \"id\": 2, \"name\": \"React\" } ],
                          \"hireDate\": \"2023-05-10\"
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
    public ResponseEntity<Page<EmployeeResponse>> findEmployees(
            @Parameter(description = "Employee status filter", example = "ACTIVE")
            @RequestParam(required = false) String status,
            @Parameter(description = "Skill name filter", example = "Java")
            @RequestParam(required = false) String skill,
            @Parameter(description = "Department ID filter", example = "1")
            @RequestParam(required = false) Long departmentId,
            @Parameter(description = "Hire date from", example = "2024-01-01")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredFrom,
            @Parameter(description = "Hire date to", example = "2024-12-31")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredTo,
            @Parameter(description = "Pagination and sorting parameters", examples = {
                @ExampleObject(name = "default", value = "page=0&size=20"),
                @ExampleObject(name = "sorted", value = "page=0&size=10&sort=name,asc")
            })
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        
        log.debug("Fetching employees with filters - status: {}, skill: {}, department: {}, hiredFrom: {}, hiredTo: {}", 
            status, skill, departmentId, hiredFrom, hiredTo);
        
        EmployeeStatus employeeStatus = null;
        if (status != null) {
            try {
                employeeStatus = EmployeeStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(String.format(INVALID_EMPLOYEE_STATUS, status));
            }
        }
        
        Page<Employee> employees;
        
        if (employeeStatus != null || skill != null || departmentId != null || hiredFrom != null || hiredTo != null) {
            employees = employeeService.findByFilters(skill, employeeStatus, departmentId, hiredFrom, hiredTo, pageable);
        } else {
            employees = employeeService.findActiveEmployees(pageable);
        }
        
        Page<EmployeeResponse> response = employees.map(employeeMapper::toResponse);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves a specific employee by ID.
     */
    @Operation(
        summary = "Get employee by ID",
        description = "Retrieves a specific employee by their unique identifier."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Employee found and returned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmployeeResponse.class),
                examples = @ExampleObject(
                    name = "employee-detail",
                    summary = "Employee details",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Ana García\",
                      \"email\": \"ana.garcia@company.com\",
                      \"status\": \"ACTIVE\",
                      \"department\": { \"id\": 1, \"name\": \"Engineering\" },
                      \"skills\": [ { \"id\": 1, \"name\": \"Java\" } ],
                      \"hireDate\": \"2024-01-15\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Employee not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Employee not found with ID: 99\",
                      \"path\": \"/api/v1/employees/99\",
                      \"traceId\": \"a1b2c3d4-e5f6-7890\"
                    }
                    """
                )
            )
        )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public ResponseEntity<EmployeeResponse> findById(
            @Parameter(description = "Employee unique identifier", example = "1")
            @PathVariable Long id) {
        log.debug("Fetching employee with ID: {}", id);
        
        return employeeService.findById(id)
            .map(employeeMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Creates a new employee.
     * ADMIN and MANAGER users can create employees.
     */
    @Operation(
        summary = "Create new employee",
        description = "Creates a new employee. ADMIN and MANAGER users can perform this operation. Email must be unique."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Employee created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmployeeResponse.class),
                examples = @ExampleObject(
                    name = "created-employee",
                    value = """
                    {
                      \"id\": 3,
                      \"name\": \"María Rodríguez\",
                      \"email\": \"maria.rodriguez@company.com\",
                      \"status\": \"ACTIVE\",
                      \"department\": { \"id\": 2, \"name\": \"Human Resources\" },
                      \"skills\": [ { \"id\": 2, \"name\": \"React\" } ],
                      \"hireDate\": \"2024-03-01\"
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
                      \"path\": \"/api/v1/employees\",
                      \"details\": [
                        { \"field\": \"email\", \"rejectedValue\": \"\", \"message\": \"Email cannot be blank\" }
                      ]
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflict - Email already exists",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 409,
                      \"error\": \"Conflict\",
                      \"message\": \"Employee with email 'ana.garcia@company.com' already exists\",
                      \"path\": \"/api/v1/employees\"
                    }
                    """
                )
            )
        )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmployeeResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Employee creation data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeRequest.Create.class),
                    examples = @ExampleObject(
                        name = "create-employee",
                        summary = "Create María Rodríguez employee",
                        value = """
                        {
                          \"name\": \"María Rodríguez\",
                          \"email\": \"maria.rodriguez@company.com\",
                          \"status\": \"ACTIVE\",
                          \"departmentId\": 2,
                          \"skillIds\": [2],
                          \"hireDate\": \"2024-03-01\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody EmployeeRequest.Create request) {
        
        log.info("Creating new employee: {} with email: {}", request.name(), request.email());
        
        Employee created = employeeService.createEmployee(
            request.name(),
            request.email(),
            request.phone(),
            request.gender(),
            request.hireDate(),
            request.annualSalary(),
            request.departmentId(),
            request.skillIds()
        );
        
        EmployeeResponse response = employeeMapper.toResponse(created);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }
    
    /**
     * Updates an existing employee.
     * ADMIN and MANAGER users can update employees.
     */
    @Operation(
        summary = "Update employee",
        description = "Updates an existing employee. ADMIN and MANAGER users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Employee updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmployeeResponse.class),
                examples = @ExampleObject(
                    name = "updated-employee",
                    summary = "Employee updated to new department and skills",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Ana García\",
                      \"email\": \"ana.garcia@company.com\",
                      \"status\": \"ACTIVE\",
                      \"department\": { \"id\": 2, \"name\": \"Human Resources\" },
                      \"skills\": [ { \"id\": 2, \"name\": \"React\" } ],
                      \"hireDate\": \"2024-01-15\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Employee not found"),
        @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmployeeResponse> update(
            @Parameter(description = "Employee unique identifier", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Employee update data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeRequest.Update.class),
                    examples = @ExampleObject(
                        name = "update-employee",
                        summary = "Update employee to Human Resources and React skill",
                        value = """
                        {
                          \"name\": \"Ana García\",
                          \"email\": \"ana.garcia@company.com\",
                          \"status\": \"ACTIVE\",
                          \"departmentId\": 2,
                          \"skillIds\": [2],
                          \"hireDate\": \"2024-01-15\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody EmployeeRequest.Update request) {
        
        log.info("Updating employee with ID: {}", id);
        
        Employee updated = employeeService.updateEmployee(
            id,
            request.name(),
            request.email(),
            request.phone(),
            request.gender(),
            request.hireDate(),
            request.annualSalary(),
            request.status(),
            request.departmentId(),
            request.skillIds()
        );
        
        EmployeeResponse response = employeeMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Soft deletes an employee.
     * Only ADMIN users can soft delete employees.
     */
    @Operation(
        summary = "Soft delete employee",
        description = "Soft deletes an employee by their unique identifier. Only ADMIN users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Employee soft deleted successfully. No content returned."),
        @ApiResponse(
            responseCode = "404",
            description = "Employee not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Employee not found with ID: 99\",
                      \"path\": \"/api/v1/employees/99\",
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
            @Parameter(description = "Employee unique identifier", example = "1")
            @PathVariable Long id) {
        log.info("Soft deleting employee with ID: {}", id);
        
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
