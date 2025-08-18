package com.manager.people.hrms.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web MVC configuration for pagination and other web-related settings.
 * Configures pagination defaults and limits for security and performance.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * Configures pagination resolver with security and performance limits.
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
        
        resolver.setFallbackPageable(PageRequest.of(0, 20));
        
        resolver.setMaxPageSize(100);
        
        resolver.setOneIndexedParameters(false);
        
        resolver.setPageParameterName("page");
        resolver.setSizeParameterName("size");
        resolver.setQualifierDelimiter("_");
        
        resolvers.add(resolver);
    }
}
