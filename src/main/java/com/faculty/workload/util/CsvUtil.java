package com.faculty.workload.util;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RFC 4180 CSV generation helpers with spreadsheet formula-injection sanitization.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    /**
     * Escapes a textual cell for RFC 4180 CSV and mitigates formula-injection prefixes.
     *
     * @param raw raw string value (nullable)
     * @return safely quoted CSV cell
     */
    public static String escapeText(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw;
        if (!value.isEmpty()) {
            char first = value.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                value = "'" + value;
            }
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Joins ordered CSV fields into a single CRLF-free line.
     *
     * @param cells already formatted/escaped cells
     * @return comma-separated row
     */
    public static String joinRow(List<String> cells) {
        return cells.stream().collect(Collectors.joining(","));
    }
}
