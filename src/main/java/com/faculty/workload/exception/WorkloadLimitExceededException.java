package com.faculty.workload.exception;

/**
 * Thrown when assigning or reassigning a subject would exceed a faculty member's weekly hour cap.
 */
public class WorkloadLimitExceededException extends RuntimeException {

    public WorkloadLimitExceededException(String message) {
        super(message);
    }
}
