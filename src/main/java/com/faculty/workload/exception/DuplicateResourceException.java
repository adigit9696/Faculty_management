package com.faculty.workload.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when attempting to create or update a record that violates a unique key (code, name, or email).
 */
public class DuplicateResourceException extends RuntimeException {

    private final String fieldName;
    private final Map<String, String> fieldErrors;

    public DuplicateResourceException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put(fieldName, message);
        this.fieldErrors = Collections.unmodifiableMap(errors);
    }

    public DuplicateResourceException(Map<String, String> fieldErrors, String summaryMessage) {
        super(summaryMessage);
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            this.fieldName = null;
            this.fieldErrors = Collections.emptyMap();
        } else {
            this.fieldName = fieldErrors.keySet().iterator().next();
            this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
        }
    }

    public String getFieldName() {
        return fieldName;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
