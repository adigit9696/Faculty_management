package com.faculty.workload.dto;

import com.faculty.workload.model.SubjectType;

/**
 * Represents a candidate subject card inside Step 4 of Guided Subject Allocation,
 * carrying L-T-P hours, section conflict metadata, and capacity fit indicators.
 */
public class AvailableSubjectOptionDto {

    private final Long subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final int semester;
    private final int credits;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalWeeklyHours;
    private final SubjectType subjectType;
    private final String existingSectionHolder;
    private final boolean exceedsFacultyCap;
    private final int projectedHours;

    public AvailableSubjectOptionDto(
            Long subjectId,
            String subjectCode,
            String subjectName,
            int semester,
            int credits,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            int totalWeeklyHours,
            SubjectType subjectType,
            String existingSectionHolder,
            boolean exceedsFacultyCap,
            int projectedHours) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.semester = semester;
        this.credits = credits;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.totalWeeklyHours = totalWeeklyHours;
        this.subjectType = subjectType;
        this.existingSectionHolder = existingSectionHolder;
        this.exceedsFacultyCap = exceedsFacultyCap;
        this.projectedHours = projectedHours;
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

    public SubjectType getSubjectType() {
        return subjectType;
    }

    public String getExistingSectionHolder() {
        return existingSectionHolder;
    }

    public boolean isAlreadyTakenInSection() {
        return existingSectionHolder != null && !existingSectionHolder.isBlank();
    }

    public boolean isExceedsFacultyCap() {
        return exceedsFacultyCap;
    }

    public int getProjectedHours() {
        return projectedHours;
    }

    public String getLtpDisplay() {
        return lectureHours + "-" + tutorialHours + "-" + practicalHours;
    }
}
