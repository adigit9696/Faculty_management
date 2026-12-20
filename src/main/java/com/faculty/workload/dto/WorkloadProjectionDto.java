package com.faculty.workload.dto;

import com.faculty.workload.model.WorkloadStatus;

/**
 * Projected workload calculation when tentatively adding a candidate subject to a faculty member.
 */
public class WorkloadProjectionDto {

    private final Long facultyId;
    private final Long subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final int currentHours;
    private final int addedHours;
    private final int projectedHours;
    private final int maxWeeklyHours;
    private final double currentUtilizationPct;
    private final double projectedUtilizationPct;
    private final WorkloadStatus currentStatus;
    private final WorkloadStatus projectedStatus;
    private final boolean exceedsCap;
    private final boolean blockedByPolicy;

    public WorkloadProjectionDto(
            Long facultyId,
            Long subjectId,
            String subjectCode,
            String subjectName,
            int currentHours,
            int addedHours,
            int projectedHours,
            int maxWeeklyHours,
            double currentUtilizationPct,
            double projectedUtilizationPct,
            WorkloadStatus currentStatus,
            WorkloadStatus projectedStatus,
            boolean exceedsCap,
            boolean blockedByPolicy) {
        this.facultyId = facultyId;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.currentHours = currentHours;
        this.addedHours = addedHours;
        this.projectedHours = projectedHours;
        this.maxWeeklyHours = maxWeeklyHours;
        this.currentUtilizationPct = currentUtilizationPct;
        this.projectedUtilizationPct = projectedUtilizationPct;
        this.currentStatus = currentStatus;
        this.projectedStatus = projectedStatus;
        this.exceedsCap = exceedsCap;
        this.blockedByPolicy = blockedByPolicy;
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getCurrentHours() {
        return currentHours;
    }

    public int getAddedHours() {
        return addedHours;
    }

    public int getProjectedHours() {
        return projectedHours;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public double getCurrentUtilizationPct() {
        return currentUtilizationPct;
    }

    public double getProjectedUtilizationPct() {
        return projectedUtilizationPct;
    }

    public WorkloadStatus getCurrentStatus() {
        return currentStatus;
    }

    public WorkloadStatus getProjectedStatus() {
        return projectedStatus;
    }

    public boolean isExceedsCap() {
        return exceedsCap;
    }

    public boolean isBlockedByPolicy() {
        return blockedByPolicy;
    }
}
