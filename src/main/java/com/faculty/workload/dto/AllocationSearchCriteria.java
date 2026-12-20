package com.faculty.workload.dto;

/**
 * Filter, sort, and pagination parameters for the Course Allocations directory.
 */
public class AllocationSearchCriteria {

    private String keyword;
    private String academicYear;
    private Long departmentId;
    private Long facultyId;
    private String sortBy = "allocatedOn";
    private String sortDir = "desc";
    private int page = 1;
    private int size = 10;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
    }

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

    public Long getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Long facultyId) {
        this.facultyId = facultyId;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = (sortBy == null || sortBy.isBlank()) ? "allocatedOn" : sortBy.trim();
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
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
        return keyword != null || academicYear != null || departmentId != null || facultyId != null;
    }
}
