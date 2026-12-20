package com.faculty.workload.dto;

import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.model.WorkloadStatus;

import java.time.LocalDate;

/**
 * Read projection for Faculty Directory rows, department rosters, and mobile cards.
 */
public class FacultyListItemDto {

    private final Long id;
    private final String employeeCode;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String designation;
    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final String qualification;
    private final LocalDate joiningDate;
    private final int maxWeeklyHours;
    private final FacultyStatus status;
    private final int allocationCount;
    private final int assignedHours;
    private double utilizationPct;
    private WorkloadStatus workloadStatus = WorkloadStatus.UNDER_LOADED;

    public FacultyListItemDto(
            Long id,
            String employeeCode,
            String fullName,
            String email,
            String phone,
            String designation,
            Long departmentId,
            String departmentCode,
            String departmentName,
            String qualification,
            LocalDate joiningDate,
            int maxWeeklyHours,
            FacultyStatus status,
            int allocationCount,
            int assignedHours) {
        this.id = id;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.designation = designation;
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.qualification = qualification;
        this.joiningDate = joiningDate;
        this.maxWeeklyHours = maxWeeklyHours;
        this.status = status;
        this.allocationCount = allocationCount;
        this.assignedHours = assignedHours;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDesignation() {
        return designation;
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

    public String getQualification() {
        return qualification;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public FacultyStatus getStatus() {
        return status;
    }

    public int getAllocationCount() {
        return allocationCount;
    }

    public int getAssignedHours() {
        return assignedHours;
    }

    public double getUtilizationPct() {
        return utilizationPct;
    }

    public void setUtilizationPct(double utilizationPct) {
        this.utilizationPct = utilizationPct;
    }

    public WorkloadStatus getWorkloadStatus() {
        return workloadStatus;
    }

    public void setWorkloadStatus(WorkloadStatus workloadStatus) {
        this.workloadStatus = workloadStatus;
    }

    public boolean isDeletable() {
        return allocationCount == 0;
    }
}
