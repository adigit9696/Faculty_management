package com.faculty.workload.dto;

/**
 * Encapsulates search, multi-facet filter, sort, and pagination parameters for the Subject Catalog.
 */
public class SubjectSearchCriteria {

    private String keyword;
    private Long departmentId;
    private Integer semester;
    private String type;
    private String sortBy = "subjectCode";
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

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = (type == null || type.isBlank()) ? null : type.trim().toUpperCase();
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = (sortBy == null || sortBy.isBlank()) ? "subjectCode" : sortBy.trim();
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
        return keyword != null || departmentId != null || semester != null || type != null;
    }
}
