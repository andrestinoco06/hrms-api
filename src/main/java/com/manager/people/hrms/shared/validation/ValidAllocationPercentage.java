package com.manager.people.hrms.shared.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Custom validation annotation for allocation percentage business rules.
 * Validates that allocation is within valid range and follows business constraints.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllocationPercentageValidator.class)
@Documented
public @interface ValidAllocationPercentage {
    
    String message() default "Allocation percentage must be between 1 and 100";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Minimum allowed allocation percentage.
     */
    int min() default 1;
    
    /**
     * Maximum allowed allocation percentage.
     */
    int max() default 100;
}
