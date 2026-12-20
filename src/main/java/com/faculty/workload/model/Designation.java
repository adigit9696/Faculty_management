package com.faculty.workload.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Institutional academic designations supported by the Faculty Workload Management System.
 */
public enum Designation {
    PROFESSOR("Professor", 14),
    ASSOCIATE_PROFESSOR("Associate Professor", 16),
    ASSISTANT_PROFESSOR("Assistant Professor", 18),
    LECTURER("Lecturer", 20);

    private final String label;
    private final int recommendedMaxHours;

    Designation(String label, int recommendedMaxHours) {
        this.label = label;
        this.recommendedMaxHours = recommendedMaxHours;
    }

    public String getLabel() {
        return label;
    }

    public int getRecommendedMaxHours() {
        return recommendedMaxHours;
    }

    /**
     * Resolves a {@link Designation} from its display label case-insensitively.
     *
     * @param label display label stored in database or submitted by form
     * @return matching {@link Designation}, if valid
     */
    public static Optional<Designation> fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return Optional.empty();
        }
        String normalized = label.trim();
        return Arrays.stream(values())
                .filter(d -> d.label.equalsIgnoreCase(normalized))
                .findFirst();
    }
}
