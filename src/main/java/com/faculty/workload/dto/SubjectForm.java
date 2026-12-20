package com.faculty.workload.dto;

import com.faculty.workload.model.SubjectType;
import com.faculty.workload.validation.ValidSubjectHours;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Form-backing DTO for creating and editing an academic course/subject with Jakarta Bean Validation.
 */
@ValidSubjectHours
public class SubjectForm {

    private Long id;

    @NotBlank(message = "Subject Code is required")
    @Size(min = 3, max = 20, message = "Subject Code must be 3 to 20 characters")
    @Pattern(
            regexp = "^[A-Z]{2,6}-?\\d{3,4}[A-Z]?$",
            message = "Subject Code must follow institutional format (e.g. CS502, EC301, CSE-401)"
    )
    private String subjectCode;

    @NotBlank(message = "Subject Name is required")
    @Size(min = 2, max = 150, message = "Subject Name must be between 2 and 150 characters")
    private String subjectName;

    @NotNull(message = "Department is required")
    private Long departmentId;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be between 1 and 8")
    @Max(value = 8, message = "Semester must be between 1 and 8")
    private Integer semester = 1;

    @NotNull(message = "Credits is required")
    @Min(value = 1, message = "Credits must be between 1 and 10")
    @Max(value = 10, message = "Credits must be between 1 and 10")
    private Integer credits = 4;

    @NotNull(message = "Lecture Hours is required")
    @Min(value = 0, message = "Lecture Hours cannot be negative")
    @Max(value = 20, message = "Lecture Hours cannot exceed 20")
    private Integer lectureHours = 3;

    @NotNull(message = "Tutorial Hours is required")
    @Min(value = 0, message = "Tutorial Hours cannot be negative")
    @Max(value = 20, message = "Tutorial Hours cannot exceed 20")
    private Integer tutorialHours = 1;

    @NotNull(message = "Practical Hours is required")
    @Min(value = 0, message = "Practical Hours cannot be negative")
    @Max(value = 20, message = "Practical Hours cannot exceed 20")
    private Integer practicalHours = 0;

    @NotNull(message = "Course Type is required")
    private SubjectType type = SubjectType.THEORY;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode == null ? null : subjectCode.trim().toUpperCase(Locale.ROOT);
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName == null ? null : subjectName.trim();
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

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Integer getLectureHours() {
        return lectureHours;
    }

    public void setLectureHours(Integer lectureHours) {
        this.lectureHours = lectureHours;
    }

    public Integer getTutorialHours() {
        return tutorialHours;
    }

    public void setTutorialHours(Integer tutorialHours) {
        this.tutorialHours = tutorialHours;
    }

    public Integer getPracticalHours() {
        return practicalHours;
    }

    public void setPracticalHours(Integer practicalHours) {
        this.practicalHours = practicalHours;
    }

    public SubjectType getType() {
        return type;
    }

    public void setType(SubjectType type) {
        this.type = type;
    }

    public boolean isEditMode() {
        return id != null;
    }

    public int getComputedTotalWeeklyHours() {
        int l = lectureHours == null ? 0 : Math.max(0, lectureHours);
        int t = tutorialHours == null ? 0 : Math.max(0, tutorialHours);
        int p = practicalHours == null ? 0 : Math.max(0, practicalHours);
        return l + t + p;
    }
}
