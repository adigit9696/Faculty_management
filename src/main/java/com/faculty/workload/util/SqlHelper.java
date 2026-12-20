package com.faculty.workload.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Shared SQL/JDBC mapping and parameter-sanitization helpers for DAO implementations.
 */
public final class SqlHelper {

    private SqlHelper() {
    }

    /**
     * Converts a nullable SQL {@link Timestamp} to {@link LocalDateTime}.
     *
     * @param ts JDBC timestamp
     * @return converted local date-time, or {@code null}
     */
    public static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    /**
     * Converts a nullable SQL {@link Date} to {@link LocalDate}.
     *
     * @param date JDBC date
     * @return converted local date, or {@code null}
     */
    public static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    /**
     * Escapes LIKE wildcard tokens ({@code \}, {@code %}, {@code _}) and wraps the lower-cased
     * keyword in {@code %...%} for parameterized {@code LIKE ... ESCAPE '\\'} clauses.
     *
     * @param rawKeyword raw user search string
     * @return escaped lowercase LIKE pattern
     */
    public static String toLikePattern(String rawKeyword) {
        String escaped = rawKeyword.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
