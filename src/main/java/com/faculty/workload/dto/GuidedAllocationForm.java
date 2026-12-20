package com.faculty.workload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Form-backing DTO for the Guided Subject Allocation workflow.
 */
public class GuidedAllocationForm {

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must follow YYYY-YYYY format (e.g. 2025-2026)")
    private String academicYear;

    @NotNull(message = "Please select a department")
    private Long departmentId;

    @NotNull(message = "Please select a faculty member")
    private Long facultyId;

    @NotNull(message = "Please select a subject to assign")
    private Long subjectId;

    @NotBlank(message = "Section is required")
    @Size(min = 1, max = 10, message = "Section must be 1 to 10 characters")
    private String section = "A";

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear == null ? null : academicYear.trim();
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Long facultyId) {
        this.facultyId = facultyId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = (section == null || section.isBlank()) ? null : section.trim().toUpperCase(Locale.ROOT);
    }
}
