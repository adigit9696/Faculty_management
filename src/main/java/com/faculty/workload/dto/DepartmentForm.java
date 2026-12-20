package com.faculty.workload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Form-backing DTO for creating and editing an academic department.
 */
public class DepartmentForm {

    private Long id;

    @NotBlank(message = "Department code is required")
    @Size(min = 2, max = 16, message = "Department code must be 2 to 16 characters")
    @Pattern(regexp = "^[A-Z0-9-]{2,16}$", message = "Department code must contain only uppercase letters, digits, or hyphens (e.g. CSE)")
    private String code;

    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 120, message = "Department name must be 2 to 120 characters")
    private String name;

    @Size(max = 120, message = "Head of Department name cannot exceed 120 characters")
    private String hodName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code == null ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getHodName() {
        return hodName;
    }

    public void setHodName(String hodName) {
        if (hodName == null || hodName.isBlank()) {
            this.hodName = null;
        } else {
            this.hodName = hodName.trim();
        }
    }

    public boolean isEditMode() {
        return id != null;
    }
}
