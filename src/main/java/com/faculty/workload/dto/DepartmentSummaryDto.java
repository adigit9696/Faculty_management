package com.faculty.workload.dto;

import java.time.LocalDateTime;

/**
 * Aggregated read projection of a department paired with faculty and subject association counts.
 */
public class DepartmentSummaryDto {

    private final Long id;
    private final String code;
    private final String name;
    private final String hodName;
    private final int facultyCount;
    private final int subjectCount;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public DepartmentSummaryDto(
            Long id,
            String code,
            String name,
            String hodName,
            int facultyCount,
            int subjectCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.hodName = hodName;
        this.facultyCount = facultyCount;
        this.subjectCount = subjectCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getHodName() {
        return hodName;
    }

    public int getFacultyCount() {
        return facultyCount;
    }

    public int getSubjectCount() {
        return subjectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean isDeletable() {
        return facultyCount == 0 && subjectCount == 0;
    }
}
