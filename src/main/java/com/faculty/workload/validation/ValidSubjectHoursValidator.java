package com.faculty.workload.validation;

import com.faculty.workload.dto.SubjectForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates that {@code lectureHours + tutorialHours + practicalHours > 0},
 * attaching the violation cleanly to {@code lectureHours} for accessible field-error linking.
 */
public class ValidSubjectHoursValidator implements ConstraintValidator<ValidSubjectHours, SubjectForm> {

    @Override
    public boolean isValid(SubjectForm form, ConstraintValidatorContext context) {
        if (form == null) {
            return true;
        }
        Integer l = form.getLectureHours();
        Integer t = form.getTutorialHours();
        Integer p = form.getPracticalHours();
        if (l == null || t == null || p == null || l < 0 || t < 0 || p < 0) {
            return true; // Field-level @NotNull / @Min annotations report specific field messages
        }
        if ((l + t + p) > 0) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("lectureHours")
                .addConstraintViolation();
        return false;
    }
}
