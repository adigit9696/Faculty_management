package com.faculty.workload.dao;

import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.UnallocatedSubjectDto;

import java.util.List;
import java.util.Map;

/**
 * Efficient JOIN / GROUP BY reporting persistence contract (zero N+1 queries).
 */
public interface ReportDao {

    /**
     * Aggregated catalog &amp; allocation metrics for one department in an academic year.
     */
    record DepartmentCatalogMetrics(
            Long departmentId,
            String departmentCode,
            String departmentName,
            String hodName,
            int totalCatalogSubjects,
            int allocatedDistinctSubjects,
            int totalAllocationRows
    ) {
    }

    /**
     * Fetches faculty workload snapshots in one GROUP BY query for reports and dashboards.
     *
     * @param academicYear target academic year (nullable for all years)
     * @param departmentId optional department filter
     * @return list of raw workload snapshots
     */
    List<FacultyWorkloadSnapshot> findFacultyWorkloadSnapshots(String academicYear, Long departmentId);

    /**
     * Fetches all allocated subjects across matching faculty in a single JOIN query grouped by faculty ID,
     * eliminating N+1 lookups on Faculty-Wise Report drill-downs.
     *
     * @param academicYear target academic year (nullable for all years)
     * @param departmentId optional department filter
     * @return map keyed by {@code facultyId}
     */
    Map<Long, List<FacultyAllocatedSubjectDto>> findAllocatedSubjectsGrouped(String academicYear, Long departmentId);

    /**
     * Fetches per-department catalog subject counts and distinct allocated course counts in one query.
     *
     * @param academicYear target academic year (nullable for all years)
     * @param departmentId optional department filter
     * @return ordered list of department catalog metrics
     */
    List<DepartmentCatalogMetrics> findDepartmentCatalogMetrics(String academicYear, Long departmentId);

    /**
     * Lists subjects having zero course allocations in the specified academic year.
     *
     * @param academicYear target academic year
     * @return ordered list of unallocated courses
     */
    List<UnallocatedSubjectDto> findUnallocatedSubjects(String academicYear);
}
