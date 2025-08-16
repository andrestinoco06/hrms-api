package com.manager.people.hrms.shared.validation;

import java.time.LocalDate;

import com.manager.people.hrms.application.dto.ProjectRequest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for project date range business rule.
 * Implements the constraint that end date cannot be before start date.
 */
public class ProjectDateRangeValidator implements ConstraintValidator<ValidProjectDateRange, Object> {
    
    @Override
    public void initialize(ValidProjectDateRange constraintAnnotation) {
        // No initialization needed
    }
    
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        if (value instanceof ProjectRequest.Create createRequest) {
            startDate = createRequest.startDate();
            endDate = createRequest.endDate();
        } else if (value instanceof ProjectRequest.Update updateRequest) {
            startDate = updateRequest.startDate();
            endDate = updateRequest.endDate();
        }
        
        if (startDate == null || endDate == null) {
            return true;
        }
        
        boolean isValid = !endDate.isBefore(startDate);
        
        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                String.format("End date (%s) cannot be before start date (%s)", endDate, startDate)
            ).addConstraintViolation();
        }
        
        return isValid;
    }
}
