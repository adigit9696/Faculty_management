package com.faculty.workload.exception;

/**
 * Thrown when an allocation conflicts with an existing subject/section/year assignment or inactive faculty state.
 */
public class AllocationConflictException extends RuntimeException {

    public AllocationConflictException(String message) {
        super(message);
    }
}
