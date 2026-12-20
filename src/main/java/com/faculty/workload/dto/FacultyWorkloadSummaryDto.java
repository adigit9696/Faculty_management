package com.faculty.workload.dto;

import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.model.WorkloadStatus;

/**
 * Calculated weekly teaching workload snapshot for a faculty member in a given academic year.
 */
public class FacultyWorkloadSummaryDto {

    private final Long facultyId;
    private final String employeeCode;
    private final String fullName;
    private final String designation;
    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final FacultyStatus facultyStatus;
    private final String academicYear;
    private final int subjectsCount;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int assignedHours;
    private final int maxWeeklyHours;
    private final double utilizationPct;
    private final WorkloadStatus workloadStatus;

    public FacultyWorkloadSummaryDto(
            Long facultyId,
            String employeeCode,
            String fullName,
            String designation,
            Long departmentId,
            String departmentCode,
            String departmentName,
            FacultyStatus facultyStatus,
            String academicYear,
            int subjectsCount,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            int assignedHours,
            int maxWeeklyHours,
            double utilizationPct,
            WorkloadStatus workloadStatus) {
        this.facultyId = facultyId;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.designation = designation;
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.facultyStatus = facultyStatus;
        this.academicYear = academicYear;
        this.subjectsCount = subjectsCount;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.assignedHours = assignedHours;
        this.maxWeeklyHours = maxWeeklyHours;
        this.utilizationPct = utilizationPct;
        this.workloadStatus = workloadStatus;
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getFullName() {
        return fullName;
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

    public FacultyStatus getFacultyStatus() {
        return facultyStatus;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public int getSubjectsCount() {
        return subjectsCount;
    }

    public int getLectureHours() {
        return lectureHours;
    }

    public int getTutorialHours() {
        return tutorialHours;
    }

    public int getPracticalHours() {
        return practicalHours;
    }

    public int getAssignedHours() {
        return assignedHours;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public int getRemainingHours() {
        return maxWeeklyHours - assignedHours;
    }

    public double getUtilizationPct() {
        return utilizationPct;
    }

    public WorkloadStatus getWorkloadStatus() {
        return workloadStatus;
    }

    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "FA";
        }
        String[] tokens = fullName.replaceAll("^(Dr\\.|Prof\\.)\\s*", "").trim().split("\\s+");
        if (tokens.length == 1) {
            return tokens[0].substring(0, Math.min(2, tokens[0].length())).toUpperCase();
        }
        return ("" + tokens[0].charAt(0) + tokens[tokens.length - 1].charAt(0)).toUpperCase();
    }
}
