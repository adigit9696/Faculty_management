package com.faculty.workload.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Shared helpers for normalizing page numbers, sizes, and URL-encoded query parameters.
 */
public final class PaginationUtil {

    private PaginationUtil() {
    }

    /**
     * Clamps requested page size to institutional limits [1, maxPageSize].
     *
     * @param requestedSize requested page size (may be <= 0)
     * @param defaultSize   configured default page size
     * @param maxSize       configured hard maximum page size
     * @return sanitized page size
     */
    public static int normalizePageSize(int requestedSize, int defaultSize, int maxSize) {
        if (requestedSize <= 0) {
            return defaultSize;
        }
        return Math.min(requestedSize, Math.max(1, maxSize));
    }

    /**
     * Clamps a 1-based page number to {@code [1, max(1, totalPages)]} so out-of-range page requests land gracefully.
     *
     * @param requestedPage 1-based page number
     * @param totalItems    total matching row count
     * @param pageSize      rows per page
     * @return clamped 1-based page number
     */
    public static int clampPage(int requestedPage, long totalItems, int pageSize) {
        if (totalItems <= 0L) {
            return 1;
        }
        int totalPages = (int) Math.ceil((double) totalItems / Math.max(1, pageSize));
        return Math.min(Math.max(1, requestedPage), Math.max(1, totalPages));
    }

    /**
     * Computes SQL {@code OFFSET} for a sanitized 1-based page number and size.
     *
     * @param page     sanitized 1-based page number
     * @param pageSize sanitized page size
     * @return non-negative SQL offset
     */
    public static int calculateOffset(int page, int pageSize) {
        return Math.max(0, (Math.max(1, page) - 1) * Math.max(1, pageSize));
    }

    /**
     * Builds an ampersand-prefixed query suffix (e.g. {@code &keyword=cse&sortBy=fullName})
     * skipping null or blank entries, suitable for {@code <fwms:pagination querySuffix="..." />}.
     *
     * @param params ordered key/value query parameters
     * @return URL-encoded query suffix beginning with {@code &} when non-empty, or empty string
     */
    public static String buildQuerySuffix(Map<String, ?> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, ?> entry : params.entrySet()) {
            Object rawVal = entry.getValue();
            if (rawVal == null) {
                continue;
            }
            String strVal = rawVal.toString().trim();
            if (strVal.isEmpty()) {
                continue;
            }
            sb.append('&')
              .append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
              .append('=')
              .append(URLEncoder.encode(strVal, StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
