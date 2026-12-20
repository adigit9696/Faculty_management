package com.faculty.workload.dto;

import com.faculty.workload.model.WorkloadStatus;

/**
 * Aggregated departmental teaching workload metrics for the Department-Wise Report and Dashboard chart.
 */
public class DepartmentReportRowDto {

    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final String hodName;
    private final int facultyCount;
    private final int subjectCount;
    private final int allocatedCount;
    private final int totalHours;
    private final double avgWorkloadPerFaculty;
    private final double avgUtilizationPct;
    private final int underLoadedCount;
    private final int optimalCount;
    private final int overloadedCount;
    private final double underLoadedPct;
    private final double optimalPct;
    private final double overloadedPct;
    private final WorkloadStatus healthStatus;

    public DepartmentReportRowDto(
            Long departmentId,
            String departmentCode,
            String departmentName,
            String hodName,
            int facultyCount,
            int subjectCount,
            int allocatedCount,
            int totalHours,
            double avgWorkloadPerFaculty,
            double avgUtilizationPct,
            int underLoadedCount,
            int optimalCount,
            int overloadedCount,
            double underLoadedPct,
            double optimalPct,
            double overloadedPct,
            WorkloadStatus healthStatus) {
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.hodName = hodName;
        this.facultyCount = facultyCount;
        this.subjectCount = subjectCount;
        this.allocatedCount = allocatedCount;
        this.totalHours = totalHours;
        this.avgWorkloadPerFaculty = avgWorkloadPerFaculty;
        this.avgUtilizationPct = avgUtilizationPct;
        this.underLoadedCount = underLoadedCount;
        this.optimalCount = optimalCount;
        this.overloadedCount = overloadedCount;
        this.underLoadedPct = underLoadedPct;
        this.optimalPct = optimalPct;
        this.overloadedPct = overloadedPct;
        this.healthStatus = healthStatus;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getHodName() {
        return hodName;
    }

    public int getFacultyCount() {
        return facultyCount;
    }

    public int getSubjectCount() {
        return subjectCount;
    }

    public int getAllocatedCount() {
        return allocatedCount;
    }

    public int getTotalHours() {
        return totalHours;
    }

    public double getAvgWorkloadPerFaculty() {
        return avgWorkloadPerFaculty;
    }

    public double getAvgUtilizationPct() {
        return avgUtilizationPct;
    }

    public int getUnderLoadedCount() {
        return underLoadedCount;
    }

    public int getOptimalCount() {
        return optimalCount;
    }

    public int getOverloadedCount() {
        return overloadedCount;
    }

    public double getUnderLoadedPct() {
        return underLoadedPct;
    }

    public double getOptimalPct() {
        return optimalPct;
    }

    public double getOverloadedPct() {
        return overloadedPct;
    }

    public WorkloadStatus getHealthStatus() {
        return healthStatus;
    }
}
