package com.manager.people.hrms.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for allocation percentage business rule.
 * Ensures allocation is within the specified range.
 */
public class AllocationPercentageValidator implements ConstraintValidator<ValidAllocationPercentage, Integer> {
    
    private int min;
    private int max;
    
    @Override
    public void initialize(ValidAllocationPercentage constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }
    
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        
        boolean isValid = value >= min && value <= max;
        
        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                String.format("Allocation percentage must be between %d and %d, got: %d", min, max, value)
            ).addConstraintViolation();
        }
        
        return isValid;
    }
}
