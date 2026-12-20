package com.faculty.workload.dto;

import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.validation.AllowedDesignation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Form-backing DTO for adding and updating faculty profiles with Jakarta Bean Validation rules.
 */
public class FacultyForm {

    private Long id;

    @NotBlank(message = "Employee Code is required")
    @Size(max = 20, message = "Employee Code cannot exceed 20 characters")
    @Pattern(
            regexp = "^FAC-[A-Z]{2,6}-\\d{3,4}$",
            message = "Employee Code must follow FAC-DEPT-000 format (e.g. FAC-CSE-001)"
    )
    private String employeeCode;

    @NotBlank(message = "Full Name is required")
    @Size(min = 2, max = 120, message = "Full Name must be between 2 and 120 characters")
    private String fullName;

    @NotBlank(message = "Institutional Email is required")
    @Email(message = "Please enter a valid email address")
    @Size(max = 160, message = "Email address cannot exceed 160 characters")
    private String email;

    @Pattern(
            regexp = "^[+0-9()\\-\\s]{7,20}$",
            message = "Phone number must be 7 to 20 characters (digits, +, spaces, parentheses, hyphens)"
    )
    private String phone;

    @NotBlank(message = "Academic Designation is required")
    @AllowedDesignation
    private String designation;

    @NotNull(message = "Department is required")
    private Long departmentId;

    @Size(max = 120, message = "Qualification cannot exceed 120 characters")
    private String qualification;

    @NotNull(message = "Joining Date is required")
    @PastOrPresent(message = "Joining Date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate joiningDate;

    @NotNull(message = "Max Weekly Hours is required")
    @Min(value = 1, message = "Max Weekly Hours must be at least 1 hour")
    @Max(value = 40, message = "Max Weekly Hours cannot exceed 40 hours")
    private Integer maxWeeklyHours = 18;

    @NotNull(message = "Status is required")
    private FacultyStatus status = FacultyStatus.ACTIVE;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode == null ? null : employeeCode.trim().toUpperCase(Locale.ROOT);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName == null ? null : fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = (designation == null || designation.isBlank()) ? null : designation.trim();
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = (qualification == null || qualification.isBlank()) ? null : qualification.trim();
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public Integer getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public void setMaxWeeklyHours(Integer maxWeeklyHours) {
        this.maxWeeklyHours = maxWeeklyHours;
    }

    public FacultyStatus getStatus() {
        return status;
    }

    public void setStatus(FacultyStatus status) {
        this.status = status;
    }

    public boolean isEditMode() {
        return id != null;
    }
}
