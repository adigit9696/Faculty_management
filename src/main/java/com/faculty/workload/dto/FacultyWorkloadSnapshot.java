package com.faculty.workload.dto;

import com.faculty.workload.model.FacultyStatus;

/**
 * Raw SQL workload aggregation row returned by DAO queries prior to threshold evaluation in
 * {@link com.faculty.workload.service.WorkloadService}.
 */
public class FacultyWorkloadSnapshot {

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
    private final int maxWeeklyHours;

    public FacultyWorkloadSnapshot(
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
            int maxWeeklyHours) {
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
        this.maxWeeklyHours = maxWeeklyHours;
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
        return lectureHours + tutorialHours + practicalHours;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }
}
