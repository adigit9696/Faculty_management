package com.faculty.workload.model;

/**
 * Roster availability status stored in {@code faculty.status}.
 */
public enum FacultyStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String label;

    FacultyStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
