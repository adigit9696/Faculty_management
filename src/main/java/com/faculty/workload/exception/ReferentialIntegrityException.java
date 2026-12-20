package com.faculty.workload.exception;

/**
 * Thrown when attempting to delete a record that is still referenced by active child records.
 */
public class ReferentialIntegrityException extends RuntimeException {

    public ReferentialIntegrityException(String message) {
        super(message);
    }
}
