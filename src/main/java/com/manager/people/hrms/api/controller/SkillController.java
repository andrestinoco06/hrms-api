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

import com.manager.people.hrms.application.dto.SkillRequest;
import com.manager.people.hrms.application.dto.SkillResponse;
import com.manager.people.hrms.application.mapper.SkillMapper;
import com.manager.people.hrms.application.service.SkillService;
import com.manager.people.hrms.domain.model.Skill;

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
 * Skill REST controller.
 * Manages technical skills catalog with role-based authorization.
 * 
 * Authorization Rules:
 * - ADMIN: Full CRUD access
 * - MANAGER: Read and Update only
 * - VIEWER: Read only
 */
@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Skills", description = "Skill management for tracking employee competencies. Only ADMIN can create/delete skills.")
@SecurityRequirement(name = "bearerAuth")
public class SkillController {
    
    private final SkillService skillService;
    private final SkillMapper skillMapper;
    
    /**
     * Retrieves all skills with pagination and sorting.
     */
    @Operation(
        summary = "Get all skills",
        description = "Retrieves a paginated list of all skills. Supports sorting by any field."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Skills retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class),
                examples = @ExampleObject(
                    name = "skills-page-response",
                    summary = "Skills page with multiple skills",
                    value = """
                    {
                      \"content\": [
                        { \"id\": 1, \"name\": \"Java\", \"category\": \"BACKEND\" },
                        { \"id\": 2, \"name\": \"React\", \"category\": \"FRONTEND\" },
                        { \"id\": 3, \"name\": \"PostgreSQL\", \"category\": \"DATABASE\" }
                      ],
                      \"pageable\": { \"pageNumber\": 0, \"pageSize\": 20 },
                      \"totalElements\": 3,
                      \"totalPages\": 1,
                      \"size\": 20,
                      \"number\": 0,
                      \"first\": true,
                      \"last\": true,
                      \"numberOfElements\": 3,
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
    public ResponseEntity<Page<SkillResponse>> findAll(
            @Parameter(description = "Pagination and sorting parameters", examples = {
                @ExampleObject(name = "default", value = "page=0&size=20"),
                @ExampleObject(name = "sorted", value = "page=0&size=10&sort=name,asc")
            })
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        
        log.debug("Fetching skills with pagination: {}", pageable);
        
        Page<Skill> skills = skillService.findAll(pageable);
        Page<SkillResponse> response = skills.map(skillMapper::toResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves a specific skill by ID.
     */
    @Operation(
        summary = "Get skill by ID",
        description = "Retrieves a specific skill by its unique identifier."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Skill found and returned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SkillResponse.class),
                examples = @ExampleObject(
                    name = "skill-detail",
                    summary = "Skill details",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Java\",
                      \"category\": \"BACKEND\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Skill not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Skill not found with ID: 99\",
                      \"path\": \"/api/v1/skills/99\",
                      \"traceId\": \"a1b2c3d4-e5f6-7890\"
                    }
                    """
                )
            )
        )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VIEWER')")
    public ResponseEntity<SkillResponse> findById(
            @Parameter(description = "Skill unique identifier", example = "1")
            @PathVariable Long id) {
        log.debug("Fetching skill with ID: {}", id);
        
        return skillService.findById(id)
            .map(skillMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Creates a new skill.
     * Only ADMIN users can create skills.
     */
    @Operation(
        summary = "Create new skill",
        description = "Creates a new skill. Only ADMIN users can perform this operation. Skill names must be unique."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Skill created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SkillResponse.class),
                examples = @ExampleObject(
                    name = "created-skill",
                    value = """
                    {
                      \"id\": 4,
                      \"name\": \"Spring Boot\",
                      \"category\": \"BACKEND\"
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
                      \"path\": \"/api/v1/skills\",
                      \"details\": [
                        { \"field\": \"name\", \"rejectedValue\": \"\", \"message\": \"Skill name cannot be blank\" }
                      ]
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflict - Skill name already exists",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 409,
                      \"error\": \"Conflict\",
                      \"message\": \"Skill with name 'Java' already exists\",
                      \"path\": \"/api/v1/skills\"
                    }
                    """
                )
            )
        )
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SkillResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Skill creation data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SkillRequest.Create.class),
                    examples = @ExampleObject(
                        name = "create-skill",
                        summary = "Create Spring Boot skill",
                        value = """
                        {
                          \"name\": \"Spring Boot\",
                          \"category\": \"BACKEND\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody SkillRequest.Create request) {
        
        log.info("Creating new skill: {} in category: {}", request.name(), request.category());
        
        Skill created = skillService.createSkill(request.name(), request.category());
        SkillResponse response = skillMapper.toResponse(created);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }
    
    /**
     * Updates an existing skill.
     * ADMIN and MANAGER users can update skills.
     */
    @Operation(
        summary = "Update skill",
        description = "Updates an existing skill. ADMIN and MANAGER users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Skill updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SkillResponse.class),
                examples = @ExampleObject(
                    name = "updated-skill",
                    summary = "Skill updated to new name/category",
                    value = """
                    {
                      \"id\": 1,
                      \"name\": \"Spring Boot\",
                      \"category\": \"BACKEND\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Skill not found"),
        @ApiResponse(responseCode = "409", description = "Skill name already exists")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SkillResponse> update(
            @Parameter(description = "Skill unique identifier", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Skill update data",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SkillRequest.Update.class),
                    examples = @ExampleObject(
                        name = "update-skill",
                        summary = "Update skill to Spring Boot",
                        value = """
                        {
                          \"name\": \"Spring Boot\",
                          \"category\": \"BACKEND\"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody SkillRequest.Update request) {
        
        log.info("Updating skill with ID: {}", id);
        
        Skill updated = skillService.updateSkill(id, request.name(), request.category());
        SkillResponse response = skillMapper.toResponse(updated);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a skill.
     * Only ADMIN users can delete skills.
     */
    @Operation(
        summary = "Delete skill",
        description = "Deletes a skill by its unique identifier. Only ADMIN users can perform this operation."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Skill deleted successfully. No content returned."),
        @ApiResponse(
            responseCode = "404",
            description = "Skill not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      \"timestamp\": \"2024-03-20T14:15:00\",
                      \"status\": 404,
                      \"error\": \"Not Found\",
                      \"message\": \"Skill not found with ID: 99\",
                      \"path\": \"/api/v1/skills/99\",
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
            @Parameter(description = "Skill unique identifier", example = "1")
            @PathVariable Long id) {
        log.info("Deleting skill with ID: {}", id);
        
        skillService.deleteSkill(id);
        return ResponseEntity.noContent().build();
    }
}
