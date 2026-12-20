package com.faculty.workload.exception;

/**
 * Thrown when a requested entity (department, faculty, subject, allocation) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
