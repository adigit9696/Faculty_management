package com.faculty.workload.validation;

import com.faculty.workload.model.Designation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator verifying that non-blank designations match a defined {@link Designation} label.
 */
public class AllowedDesignationValidator implements ConstraintValidator<AllowedDesignation, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank handles presence
        }
        return Designation.fromLabel(value).isPresent();
    }
}
