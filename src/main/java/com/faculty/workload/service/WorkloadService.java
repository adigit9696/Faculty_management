package com.faculty.workload.service;

import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.WorkloadProjectionDto;
import com.faculty.workload.model.WorkloadStatus;

import java.util.List;

/**
 * Single source of truth for teaching workload calculation, utilization percentages,
 * threshold status evaluation, and over-allocation policy enforcement across the application.
 */
public interface WorkloadService {

    /**
     * Computes percentage utilization rounded to 1 decimal place:
     * {@code assignedHours / maxWeeklyHours * 100}.
     *
     * @param assignedHours  sum of (L + T + P) weekly hours across allocated subjects
     * @param maxWeeklyHours configured weekly cap for the faculty member
     * @return percentage (0.0 when {@code maxWeeklyHours <= 0})
     */
    double calculateUtilizationPct(int assignedHours, int maxWeeklyHours);

    /**
     * Evaluates workload status ({@code UNDER_LOADED}, {@code OPTIMAL}, {@code OVERLOADED})
     * using configured thresholds.
     *
     * @param utilizationPct utilization percentage
     * @return evaluated {@link WorkloadStatus}
     */
    WorkloadStatus evaluateStatus(double utilizationPct);

    /**
     * Convenience overload computing utilization first and returning {@link WorkloadStatus}.
     *
     * @param assignedHours  assigned weekly hours
     * @param maxWeeklyHours max weekly hours
     * @return evaluated {@link WorkloadStatus}
     */
    WorkloadStatus evaluateStatus(int assignedHours, int maxWeeklyHours);

    /**
     * Converts a raw database aggregation row into a complete {@link FacultyWorkloadSummaryDto}.
     *
     * @param snapshot raw DAO aggregation snapshot
     * @return calculated summary DTO
     */
    FacultyWorkloadSummaryDto toSummaryDto(FacultyWorkloadSnapshot snapshot);

    /**
     * Fetches and calculates the current weekly teaching workload for one faculty member in an academic year.
     *
     * @param facultyId    faculty primary key
     * @param academicYear academic year (defaults to configured year when null/blank)
     * @return calculated workload summary
     */
    FacultyWorkloadSummaryDto getFacultyWorkload(Long facultyId, String academicYear);

    /**
     * Lists calculated workload summaries for active faculty members in a department.
     *
     * @param departmentId department primary key
     * @param academicYear academic year
     * @return ordered list of workload summaries
     */
    List<FacultyWorkloadSummaryDto> listActiveDepartmentWorkloads(Long departmentId, String academicYear);

    /**
     * Lists calculated workload summaries across all active faculty members institution-wide.
     *
     * @param academicYear academic year
     * @return ordered list of workload summaries
     */
    List<FacultyWorkloadSummaryDto> listAllActiveFacultyWorkloads(String academicYear);

    /**
     * Computes live projected workload impact if a candidate subject were added to a faculty member.
     *
     * @param facultyId    faculty primary key
     * @param subjectId    candidate subject primary key
     * @param academicYear academic year
     * @return current vs. projected workload metrics and block status
     */
    WorkloadProjectionDto projectWorkload(Long facultyId, Long subjectId, String academicYear);

    /**
     * Indicates whether exceeding a faculty member's maximum weekly hours should block allocations.
     *
     * @return {@code true} when strict capacity blocking is enabled
     */
    boolean isOverAllocationBlocked();

    double getUnderLoadedThreshold();

    double getOptimalMaxThreshold();

    String getDefaultAcademicYear();
}
