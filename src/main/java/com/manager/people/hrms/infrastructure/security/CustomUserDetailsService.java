package com.manager.people.hrms.infrastructure.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.manager.people.hrms.domain.model.Role;
import static com.manager.people.hrms.shared.exception.ErrorMessages.USER_NOT_FOUND;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom UserDetailsService implementation for JWT authentication.
 * 
 * This service loads demo users from the DEMO_USERS environment variable.
 * If the environment variable is not set, no users will be available for authentication.
 * 
 * Environment Variable Format:
 * DEMO_USERS=username1:password1:ROLE1,username2:password2:ROLE2
 * 
 * Example:
 * DEMO_USERS=admin:admin123:ADMIN,manager:manager123:MANAGER,viewer:viewer123:VIEWER
 * 
 * For production environments, this would delegate to a database-backed user repository.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    
    private final PasswordEncoder passwordEncoder;
    
    @Value("${DEMO_USERS:}")
    private String demoUsersConfig;
    
    private Map<String, DemoUser> users;
    
    /**
     * Initializes the demo users from environment variable during application startup.
     * If DEMO_USERS environment variable is not set or empty, no users will be loaded.
     */
    @PostConstruct
    private void initUsers() {
        log.info("Raw DEMO_USERS value: '{}'", demoUsersConfig);
        
        if (demoUsersConfig == null || demoUsersConfig.trim().isEmpty()) {
            log.warn("DEMO_USERS environment variable not set or empty. No demo users will be available for authentication.");
            this.users = Collections.emptyMap();
            return;
        }
        
        try {
            this.users = Arrays.stream(demoUsersConfig.split(","))
                .map(String::trim)
                .filter(userConfig -> !userConfig.isEmpty())
                .map(this::parseUser)
                .collect(Collectors.toMap(u -> u.username.toLowerCase(), u -> u));
            
            log.info("Successfully loaded {} demo users from DEMO_USERS environment variable", users.size());
            
            users.values().forEach(user ->
                log.info("Loaded user: {} with role: {}", user.username, user.role));

        } catch (Exception e) {
            log.error("Failed to parse DEMO_USERS environment variable: {}", demoUsersConfig, e);
            this.users = Collections.emptyMap();
        }
    }
    
    /**
     * Loads user details by username for Spring Security authentication.
     * 
     * @param username the username to load details for
     * @return UserDetails object containing user information and authorities
     * @throws UsernameNotFoundException if user is not found or no users are configured
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (users.isEmpty()) {
            log.debug("No users configured. Authentication failed for username: {}", username);
            throw new UsernameNotFoundException(String.format(USER_NOT_FOUND, username));
        }
        
        DemoUser user = users.get(username.toLowerCase());
        if (user == null) {
            log.debug("User not found in configured demo users: {}", username);
            throw new UsernameNotFoundException(String.format(USER_NOT_FOUND, username));
        }
        
        log.debug("Successfully loaded user details for: {}", username);
        return new CustomUserDetails(user.username, passwordEncoder.encode(user.password), user.role);
    }
    
    /**
     * Validates user credentials for login authentication.
     * 
     * @param username the username to validate
     * @param password the raw password to validate
     * @return true if credentials are valid, false otherwise
     */
    public boolean validateCredentials(String username, String password) {
        try {
            UserDetails userDetails = loadUserByUsername(username);
            boolean isValid = passwordEncoder.matches(password, userDetails.getPassword());
            
            if (isValid) {
                log.info("Successful authentication for user: {}", username);
            } else {
                log.warn("Invalid password for user: {}", username);
            }
            
            return isValid;
        } catch (UsernameNotFoundException e) {
            log.warn("Authentication attempt for non-existent user: {}", username);
            return false;
        }
    }
    
    /**
     * Retrieves the role for an authenticated user.
     * Used for JWT token generation and authorization decisions.
     * 
     * @param username the username to get role for
     * @return the user's role
     * @throws UsernameNotFoundException if user is not found
     */
    public Role getUserRole(String username) {
        CustomUserDetails userDetails = (CustomUserDetails) loadUserByUsername(username);
        return userDetails.getRole();
    }
    
    /**
     * Parses a single user configuration string into a DemoUser object.
     * Format: username:password:role
     * 
     * @param userConfig the user configuration string
     * @return parsed DemoUser object
     * @throws IllegalArgumentException if format is invalid
     */
    private DemoUser parseUser(String userConfig) {
        String[] parts = userConfig.split(":");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid user format: '" + userConfig + "'. Expected format: username:password:role");
        }
        
        String username = parts[0].trim();
        String password = parts[1].trim();
        String roleString = parts[2].trim();
        
        if (username.isEmpty() || password.isEmpty() || roleString.isEmpty()) {
            throw new IllegalArgumentException("Username, password, and role cannot be empty in: '" + userConfig + "'");
        }
        
        try {
            Role role = Role.valueOf(roleString.toUpperCase());
            return new DemoUser(username, password, role);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role '" + roleString + "' in user config: '" + userConfig + "'. Valid roles: " + Arrays.toString(Role.values()));
        }
    }
    
    /**
     * Immutable value object representing a demo user configuration.
     * Encapsulates user credentials and role information.
     */
    private static class DemoUser {
        final String username;
        final String password;
        final Role role;
        
        DemoUser(String username, String password, Role role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }
}
