package com.faculty.workload.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes shared institutional layout model attributes across all MVC views.
 */
@ControllerAdvice(basePackages = "com.faculty.workload.controller")
public class GlobalModelAttributesAdvice {

    private final String defaultAcademicYear;

    public GlobalModelAttributesAdvice(@Value("${app.defaultAcademicYear:2025-2026}") String defaultAcademicYear) {
        this.defaultAcademicYear = defaultAcademicYear;
    }

    @ModelAttribute("activeAcademicYear")
    public String activeAcademicYear() {
        return defaultAcademicYear;
    }
}
