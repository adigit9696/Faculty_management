package com.faculty.workload.dto;

import com.faculty.workload.model.FacultyStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Full profile projection rendered on the Faculty Detail view.
 * Includes database allocation count for safe-delete transparency in Phase 3;
 * live teaching workload breakdown is populated starting Phase 5.
 */
public class FacultyDetailDto {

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
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public FacultyDetailDto(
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
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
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
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean isDeletable() {
        return allocationCount == 0;
    }

    public String getFormattedJoiningDate() {
        if (joiningDate == null) {
            return "—";
        }
        return joiningDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
    }
}
