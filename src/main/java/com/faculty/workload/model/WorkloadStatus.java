package com.faculty.workload.model;

/**
 * Workload utilization band evaluated exclusively by {@link com.faculty.workload.service.WorkloadService}.
 */
public enum WorkloadStatus {
    UNDER_LOADED("Under-loaded"),
    OPTIMAL("Optimal"),
    OVERLOADED("Overloaded");

    private final String label;

    WorkloadStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
