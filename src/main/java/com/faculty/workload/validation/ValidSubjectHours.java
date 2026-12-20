package com.faculty.workload.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level Bean Validation constraint guaranteeing that the combined weekly hours (L + T + P)
 * for a subject exceed zero when individual hour fields are valid non-negative integers.
 */
@Documented
@Constraint(validatedBy = ValidSubjectHoursValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSubjectHours {

    String message() default "Total weekly hours (Lecture + Tutorial + Practical) must be greater than 0";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
