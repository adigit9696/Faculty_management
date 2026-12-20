package com.faculty.workload.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a designation value belongs to the institutional {@link com.faculty.workload.model.Designation} roster.
 */
@Documented
@Constraint(validatedBy = AllowedDesignationValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedDesignation {

    String message() default "Please select a valid academic designation";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
