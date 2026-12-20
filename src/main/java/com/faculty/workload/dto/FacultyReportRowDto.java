package com.faculty.workload.dto;

import com.faculty.workload.model.WorkloadStatus;

import java.util.Collections;
import java.util.List;

/**
 * Aggregated row for the Faculty-Wise Workload Report, including drill-down course details.
 */
public class FacultyReportRowDto {

    private final Long facultyId;
    private final String employeeCode;
    private final String fullName;
    private final String designation;
    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final int subjectsCount;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalHours;
    private final int maxHours;
    private final double utilizationPct;
    private final WorkloadStatus status;
    private final List<FacultyAllocatedSubjectDto> allocatedSubjects;

    public FacultyReportRowDto(
            FacultyWorkloadSummaryDto summary,
            List<FacultyAllocatedSubjectDto> allocatedSubjects) {
        this.facultyId = summary.getFacultyId();
        this.employeeCode = summary.getEmployeeCode();
        this.fullName = summary.getFullName();
        this.designation = summary.getDesignation();
        this.departmentId = summary.getDepartmentId();
        this.departmentCode = summary.getDepartmentCode();
        this.departmentName = summary.getDepartmentName();
        this.subjectsCount = summary.getSubjectsCount();
        this.lectureHours = summary.getLectureHours();
        this.tutorialHours = summary.getTutorialHours();
        this.practicalHours = summary.getPracticalHours();
        this.totalHours = summary.getAssignedHours();
        this.maxHours = summary.getMaxWeeklyHours();
        this.utilizationPct = summary.getUtilizationPct();
        this.status = summary.getWorkloadStatus();
        this.allocatedSubjects = allocatedSubjects == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(allocatedSubjects);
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

    public int getTotalHours() {
        return totalHours;
    }

    public int getMaxHours() {
        return maxHours;
    }

    public double getUtilizationPct() {
        return utilizationPct;
    }

    public WorkloadStatus getStatus() {
        return status;
    }

    public List<FacultyAllocatedSubjectDto> getAllocatedSubjects() {
        return allocatedSubjects;
    }
}
