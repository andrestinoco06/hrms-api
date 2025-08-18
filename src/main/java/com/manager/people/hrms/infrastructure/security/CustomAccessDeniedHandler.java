package com.manager.people.hrms.infrastructure.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manager.people.hrms.shared.exception.ErrorResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom Access Denied Handler for Spring Security.
 * Handles 403 Forbidden responses when authenticated users lack sufficient permissions.
 * Returns consistent JSON error responses following our application's error model.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    
    private final ObjectMapper objectMapper;
    
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                      AccessDeniedException accessDeniedException) throws IOException, ServletException {
        
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String username = request.getUserPrincipal() != null ? 
            request.getUserPrincipal().getName() : "anonymous";
        
        log.warn("Access denied [{}] for user [{}] to {}: {}", 
            traceId, username, request.getRequestURI(), accessDeniedException.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(403)
            .error("Forbidden")
            .message("Access denied. Insufficient permissions for this operation.")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
        response.getWriter().flush();
    }
}
