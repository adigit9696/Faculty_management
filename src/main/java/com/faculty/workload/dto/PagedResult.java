package com.faculty.workload.dto;

import java.util.Collections;
import java.util.List;

/**
 * Generic paginated query response container for table and card directory views.
 *
 * @param <T> row DTO type
 */
public class PagedResult<T> {

    private final List<T> items;
    private final int page;
    private final int size;
    private final long totalItems;
    private final int totalPages;

    public PagedResult(List<T> items, int page, int size, long totalItems) {
        this.items = items == null ? Collections.emptyList() : Collections.unmodifiableList(items);
        this.size = Math.max(1, size);
        this.totalItems = Math.max(0L, totalItems);
        this.totalPages = this.totalItems == 0L ? 0 : (int) Math.ceil((double) this.totalItems / this.size);
        this.page = this.totalPages == 0 ? 1 : Math.min(Math.max(1, page), this.totalPages);
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }
}
