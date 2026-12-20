package com.faculty.workload.dto;

import com.faculty.workload.util.DisplayFormatUtil;

/**
 * Course awaiting faculty assignment in the active academic year.
 */
public class UnallocatedSubjectDto {

    private final Long subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final Long departmentId;
    private final String departmentCode;
    private final int semester;
    private final int lectureHours;
    private final int tutorialHours;
    private final int practicalHours;
    private final int totalWeeklyHours;

    public UnallocatedSubjectDto(
            Long subjectId,
            String subjectCode,
            String subjectName,
            Long departmentId,
            String departmentCode,
            int semester,
            int lectureHours,
            int tutorialHours,
            int practicalHours) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.semester = semester;
        this.lectureHours = lectureHours;
        this.tutorialHours = tutorialHours;
        this.practicalHours = practicalHours;
        this.totalWeeklyHours = lectureHours + tutorialHours + practicalHours;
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

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public int getSemester() {
        return semester;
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

    public String getLtpDisplay() {
        return DisplayFormatUtil.formatLtp(lectureHours, tutorialHours, practicalHours);
    }
}
