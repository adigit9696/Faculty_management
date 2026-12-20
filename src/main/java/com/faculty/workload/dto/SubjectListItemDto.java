package com.faculty.workload.dto;

import com.faculty.workload.model.SubjectType;

/**
 * Read projection for the Subject Catalog table, mobile cards, and delete-protection checks.
 */
public class SubjectListItemDto {

    private final Long id;
    private final String subjectCode;
    private final String subjectName;
    private final Long departmentId;
    private final String departmentCode;
    private final String departmentName;
    private final int semester;
    private final int credits;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalWeeklyHours;
    private final SubjectType type;
    private final int allocationCount;
    private final String holdersSummary;

    public SubjectListItemDto(
            Long id,
            String subjectCode,
            String subjectName,
            Long departmentId,
            String departmentCode,
            String departmentName,
            int semester,
            int credits,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            int totalWeeklyHours,
            SubjectType type,
            int allocationCount,
            String holdersSummary) {
        this.id = id;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.semester = semester;
        this.credits = credits;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.totalWeeklyHours = totalWeeklyHours;
        this.type = type;
        this.allocationCount = allocationCount;
        this.holdersSummary = holdersSummary;
    }

    public Long getId() {
        return id;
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

    public int getSemester() {
        return semester;
    }

    public int getCredits() {
        return credits;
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

    public int getTotalWeeklyHours() {
        return totalWeeklyHours;
    }

    public SubjectType getType() {
        return type;
    }

    public int getAllocationCount() {
        return allocationCount;
    }

    public String getHoldersSummary() {
        return holdersSummary;
    }

    public boolean isAllocated() {
        return allocationCount > 0;
    }

    public boolean isDeletable() {
        return allocationCount == 0;
    }

    public String getLtpDisplay() {
        return lectureHours + "-" + tutorialHours + "-" + practicalHours;
    }
}
