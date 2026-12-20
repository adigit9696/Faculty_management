package com.faculty.workload.dto;

/**
 * Encapsulates search, filter, sort, and pagination parameters for the Faculty Directory.
 */
public class FacultySearchCriteria {

    private String keyword;
    private Long departmentId;
    private String designation;
    private String status;
    private String sortBy = "employeeCode";
    private String sortDir = "asc";
    private int page = 1;
    private int size = 10;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = (designation == null || designation.isBlank()) ? null : designation.trim();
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
        this.sortBy = (sortBy == null || sortBy.isBlank()) ? "employeeCode" : sortBy.trim();
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc";
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(1, page);
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public boolean isFiltered() {
        return keyword != null || departmentId != null || designation != null || status != null;
    }
}
