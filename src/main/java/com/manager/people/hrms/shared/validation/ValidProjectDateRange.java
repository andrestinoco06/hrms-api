package com.manager.people.hrms.shared.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Custom validation annotation for project date range validation.
 * Ensures end date is not before start date.
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProjectDateRangeValidator.class)
@Documented
public @interface ValidProjectDateRange {
    
    String message() default "End date cannot be before start date";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
