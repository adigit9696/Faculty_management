package com.faculty.workload.dto;

import com.faculty.workload.model.SubjectType;
import com.faculty.workload.util.DisplayFormatUtil;

import java.time.LocalDate;

/**
 * Projection of an allocated course shown on the Faculty Detail profile table.
 */
public class FacultyAllocatedSubjectDto {

    private final Long allocationId;
    private final Long subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final String academicYear;
    private final String section;
    private final int semester;
    private final SubjectType subjectType;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalHours;
    private final LocalDate allocatedOn;

    public FacultyAllocatedSubjectDto(
            Long allocationId,
            Long subjectId,
            String subjectCode,
            String subjectName,
            String academicYear,
            String section,
            int semester,
            SubjectType subjectType,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            int totalHours,
            LocalDate allocatedOn) {
        this.allocationId = allocationId;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.academicYear = academicYear;
        this.section = section;
        this.semester = semester;
        this.subjectType = subjectType;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.totalHours = totalHours;
        this.allocatedOn = allocatedOn;
    }

    public Long getAllocationId() {
        return allocationId;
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

    public String getAcademicYear() {
        return academicYear;
    }

    public String getSection() {
        return section;
    }

    public int getSemester() {
        return semester;
    }

    public SubjectType getSubjectType() {
        return subjectType;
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
