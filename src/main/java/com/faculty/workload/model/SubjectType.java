package com.faculty.workload.model;

/**
 * Academic course classification stored in {@code subject.type}.
 */
public enum SubjectType {
    THEORY("Theory", "book"),
    LAB("Lab", "sliders"),
    ELECTIVE("Elective", "star"),
    PROJECT("Project", "briefcase");

    private final String label;
    private final String iconName;

    SubjectType(String label, String iconName) {
        this.label = label;
        this.iconName = iconName;
    }

    public String getLabel() {
        return label;
    }

    public String getIconName() {
        return iconName;
    }
}
