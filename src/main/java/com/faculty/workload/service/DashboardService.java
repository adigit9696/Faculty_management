package com.faculty.workload.service;

import com.faculty.workload.dto.DashboardOverviewDto;

/**
 * Service contract aggregating real-time KPI metrics, Chart.js distribution data,
 * top overloaded faculty, and unallocated courses for the Dashboard.
 */
public interface DashboardService {

    /**
     * Loads complete dashboard overview metrics for a target academic year.
     *
     * @param academicYear academic year (defaults to configured institutional year when null/blank)
     * @return immutable {@link DashboardOverviewDto}
     */
    DashboardOverviewDto getOverview(String academicYear);
}
