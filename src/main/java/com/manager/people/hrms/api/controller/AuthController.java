package com.manager.people.hrms.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manager.people.hrms.domain.model.Role;
import com.manager.people.hrms.infrastructure.security.CustomUserDetailsService;
import com.manager.people.hrms.infrastructure.security.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Authentication controller for JWT-based login.
 * Provides endpoints for user authentication and token generation.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "JWT-based authentication endpoints. Use /auth/login to obtain access tokens for protected API operations.")
public class AuthController {
    
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    
    /**
     * Authenticates user and returns JWT token.
     */
    @Operation(
        summary = "User login",
        description = "Authenticates a user with username and password, returning a JWT token for API access."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Login successful - JWT token returned",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = LoginResponse.class),
                examples = @ExampleObject(
                    name = "successful-login",
                    summary = "Successful admin login",
                    value = """
                    {
                      \"token\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhZG1pbiIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTY5ODc2ODAwMCwiZXhwIjoxNjk4ODU0NDAwfQ.signature\",
                      \"username\": \"admin\",
                      \"role\": \"ADMIN\",
                      \"message\": \"Authentication successful\"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Authentication failed - Invalid credentials",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = LoginResponse.class),
                examples = @ExampleObject(
                    name = "invalid-credentials",
                    summary = "Wrong username or password",
                    value = """
                    {
                      \"token\": null,
                      \"username\": null,
                      \"role\": null,
                      \"message\": \"Invalid credentials\"
                    }
                    """
                )
            )
        )
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "User login credentials",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = LoginRequest.class),
                    examples = {
                        @ExampleObject(
                            name = "admin-login",
                            summary = "Admin user login",
                            value = """
                            {
                              \"username\": \"admin\",
                              \"password\": \"admin123\"
                            }
                            """
                        ),
                        @ExampleObject(
                            name = "manager-login",
                            summary = "Manager user login",
                            value = """
                            {
                              \"username\": \"manager\",
                              \"password\": \"manager123\"
                            }
                            """
                        )
                    }
                )
            )
            @Valid @RequestBody LoginRequest loginRequest) {
        log.debug("Login attempt for user: {}", loginRequest.username());

        boolean isValid = userDetailsService.validateCredentials(
            loginRequest.username(), 
            loginRequest.password()
        );
        
        if (!isValid) {
            log.warn("Invalid credentials for user: {}", loginRequest.username());
            return ResponseEntity.status(401)
                .body(new LoginResponse(null, null, null, "Invalid credentials"));
        }
        
        Role userRole = userDetailsService.getUserRole(loginRequest.username());
        String token = jwtUtil.generateToken(loginRequest.username(), userRole);
        
        log.info("User authenticated successfully: {} with role: {}", loginRequest.username(), userRole);
        
        return ResponseEntity.ok(new LoginResponse(
            token,
            loginRequest.username(),
            userRole.name(),
            "Authentication successful"
        ));
    }
    
    /**
     * Login request record.
     */
    public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,
        
        @NotBlank(message = "Password is required")
        String password
    ) {}
    
    /**
     * Login response record.
     */
    public record LoginResponse(
        String token,
        String username,
        String role,
        String message
    ) {}
}
