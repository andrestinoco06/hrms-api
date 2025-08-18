package com.manager.people.hrms.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;



/**
 * Spring Security configuration for JWT authentication and role-based authorization.
 * Configures public endpoints, protected endpoints, and role-based access control.
 * 
 * Exception Handling:
 * - 401 Unauthorized: AuthenticationEntryPoint (invalid/missing JWT)
 * - 403 Forbidden: AccessDeniedHandler (valid JWT but insufficient permissions)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    

    
    /**
     * Authentication manager bean.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    /**
     * Authentication provider with custom user details service.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(new BCryptPasswordEncoder());
        return authProvider;
    }
    
    /**
     * Security filter chain configuration.
     * Defines public endpoints, authentication requirements, and role-based access.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, 
                                         JwtAuthenticationFilter jwtAuthenticationFilter,
                                         JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                                         CustomAccessDeniedHandler customAccessDeniedHandler,
                                         DaoAuthenticationProvider authenticationProvider) throws Exception {
        http
            // Disable CSRF for REST API
            .csrf(AbstractHttpConfigurer::disable)
            
            // Configure exception handling
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(customAccessDeniedHandler))
            
            // Set session management to stateless
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/actuator/health/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // Department endpoints - ADMIN only for create/delete
                .requestMatchers(HttpMethod.POST, "/api/v1/departments/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/departments/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/departments/**").hasAnyRole("ADMIN", "MANAGER", "VIEWER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/departments/**").hasAnyRole("ADMIN", "MANAGER")
                
                // Skill endpoints - ADMIN only for create/delete
                .requestMatchers(HttpMethod.POST, "/api/v1/skills/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/skills/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/skills/**").hasAnyRole("ADMIN", "MANAGER", "VIEWER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/skills/**").hasAnyRole("ADMIN", "MANAGER")
                
                // Employee endpoints - ADMIN and MANAGER can manage
                .requestMatchers(HttpMethod.POST, "/api/v1/employees/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/employees/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/employees/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/employees/**").hasAnyRole("ADMIN", "MANAGER", "VIEWER")
                
                // Project endpoints - ADMIN and MANAGER can manage
                .requestMatchers(HttpMethod.POST, "/api/v1/projects/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/projects/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/projects/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/projects/**").hasAnyRole("ADMIN", "MANAGER", "VIEWER")
                
                // Assignment endpoints - MANAGER can manage assignments
                .requestMatchers("/api/v1/projects/*/assignments/**").hasAnyRole("ADMIN", "MANAGER")
                
                // Any other request must be authenticated
                .anyRequest().authenticated()
            );
        
        // Add authentication provider
        http.authenticationProvider(authenticationProvider);
        
        // Add JWT filter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
