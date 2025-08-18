package com.manager.people.hrms.infrastructure.config;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * JPA configuration for auditing and repository scanning.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {
    
    /**
     * Provides the current auditor for @CreatedBy and @LastModifiedBy.
     * Returns the authenticated user from JWT token or "system" if no authentication.
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            try {
                Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();
                
                if (authentication != null && authentication.isAuthenticated() && 
                    !authentication.getPrincipal().equals("anonymousUser")) {
                    return Optional.of(authentication.getName());
                }
            } catch (Exception e) {
                // Fall back to system if there's any issue getting the user
            }
            
            return Optional.of("system");
        };
    }
}
