package com.faculty.workload.dto;

/**
 * Filter and sort parameters shared by Faculty-Wise and Department-Wise workload reports.
 */
public class ReportFilterCriteria {

    private String academicYear;
    private Long departmentId;
    private String status;
    private String sortBy;
    private String sortDir = "desc";

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = (academicYear == null || academicYear.isBlank()) ? null : academicYear.trim();
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status == null || status.isBlank()) ? null : status.trim().toUpperCase();
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = (sortBy == null || sortBy.isBlank()) ? null : sortBy.trim();
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
    }

    public boolean isFiltered() {
        return departmentId != null || status != null;
    }
}
