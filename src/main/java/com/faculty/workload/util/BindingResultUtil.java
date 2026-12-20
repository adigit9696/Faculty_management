package com.faculty.workload.util;

import com.faculty.workload.exception.DuplicateResourceException;
import org.springframework.validation.BindingResult;

import java.util.Map;

/**
 * Utilities for binding service-layer field conflicts back into Spring MVC {@link BindingResult}.
 */
public final class BindingResultUtil {

    private BindingResultUtil() {
    }

    /**
     * Attaches every field conflict inside a {@link DuplicateResourceException} onto the target {@link BindingResult}
     * so both inline errors and the top accessible error summary highlight accurately.
     *
     * @param bindingResult Spring MVC form binding result
     * @param exception     caught duplicate resource exception
     */
    public static void rejectDuplicate(BindingResult bindingResult, DuplicateResourceException exception) {
        if (bindingResult == null || exception == null) {
            return;
        }
        Map<String, String> fieldErrors = exception.getFieldErrors();
        if (fieldErrors.isEmpty() && exception.getFieldName() != null) {
            bindingResult.rejectValue(exception.getFieldName(), "duplicate." + exception.getFieldName(), exception.getMessage());
            return;
        }
        for (Map.Entry<String, String> entry : fieldErrors.entrySet()) {
            bindingResult.rejectValue(entry.getKey(), "duplicate." + entry.getKey(), entry.getValue());
        }
    }
}
