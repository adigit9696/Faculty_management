package com.faculty.workload.dto;

import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.util.DisplayFormatUtil;

import java.time.LocalDate;

/**
 * Joined read projection for the Course Allocations directory table (including assigned faculty utilization).
 */
public class AllocationListItemDto {

    private final Long id;
    private final Long facultyId;
    private final String employeeCode;
    private final String facultyName;
    private final int facultyAssignedHours;
    private final int facultyMaxHours;
    private final double facultyUtilizationPct;
    private final WorkloadStatus facultyWorkloadStatus;
    private final Long subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalHours;
    private final String academicYear;
    private final String section;
    private final LocalDate allocatedOn;

    public AllocationListItemDto(
            Long id,
            Long facultyId,
            String employeeCode,
            String facultyName,
            int facultyAssignedHours,
            int facultyMaxHours,
            double facultyUtilizationPct,
            WorkloadStatus facultyWorkloadStatus,
            Long subjectId,
            String subjectCode,
            String subjectName,
            Long departmentId,
            String departmentCode,
            String departmentName,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            int totalHours,
            String academicYear,
            String section,
            LocalDate allocatedOn) {
        this.id = id;
        this.facultyId = facultyId;
        this.employeeCode = employeeCode;
        this.facultyName = facultyName;
        this.facultyAssignedHours = facultyAssignedHours;
        this.facultyMaxHours = facultyMaxHours;
        this.facultyUtilizationPct = facultyUtilizationPct;
        this.facultyWorkloadStatus = facultyWorkloadStatus;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.totalHours = totalHours;
        this.academicYear = academicYear;
        this.section = section;
        this.allocatedOn = allocatedOn;
    }

    public Long getId() {
        return id;
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public int getFacultyAssignedHours() {
        return facultyAssignedHours;
    }

    public int getFacultyMaxHours() {
        return facultyMaxHours;
    }

    public double getFacultyUtilizationPct() {
        return facultyUtilizationPct;
    }

    public WorkloadStatus getFacultyWorkloadStatus() {
        return facultyWorkloadStatus;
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

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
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

    public String getAcademicYear() {
        return academicYear;
    }

    public String getSection() {
        return section;
    }

    public LocalDate getAllocatedOn() {
        return allocatedOn;
    }

    public String getLtpDisplay() {
        return DisplayFormatUtil.formatLtp(lectureHours, tutorialHours, practicalHours);
    }

    public String getFormattedAllocatedOn() {
        return DisplayFormatUtil.formatDate(allocatedOn);
    }
}
