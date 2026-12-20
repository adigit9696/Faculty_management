package com.faculty.workload.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Shared presentation formatting helpers across projections and views.
 */
public final class DisplayFormatUtil {

    private static final DateTimeFormatter SHORT_DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private DisplayFormatUtil() {
    }

    /**
     * Formats a {@link LocalDate} into an institutional short date (e.g. {@code 15 Jul 2014}).
     *
     * @param date target date
     * @return formatted string or em-dash when null
     */
    public static String formatDate(LocalDate date) {
        return date == null ? "—" : date.format(SHORT_DATE_FMT);
    }

    /**
     * Formats Lecture-Tutorial-Practical hours into standard notation (e.g. {@code 3-1-0}).
     *
     * @param lectureHours   L hours
     * @param tutorialHours  T hours
     * @param practicalHours P hours
     * @return formatted L-T-P string
     */
    public static String formatLtp(int lectureHours, int tutorialHours, int practicalHours) {
        return lectureHours + "-" + tutorialHours + "-" + practicalHours;
    }
}
