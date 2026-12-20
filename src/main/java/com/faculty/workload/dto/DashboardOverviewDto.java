package com.faculty.workload.dto;

import java.util.Collections;
import java.util.List;

/**
 * View model container backing the final Academic Workload Overview Dashboard.
 */
public class DashboardOverviewDto {

    private final String academicYear;
    private final long activeFacultyCount;
    private final long departmentCount;
    private final long totalSubjectsCount;
    private final long allocatedDistinctSubjectsCount;
    private final double avgUtilizationPct;
    private final long overloadedFacultyCount;
    private final long totalUnallocatedSubjectsCount;
    private final List<DepartmentReportRowDto> departmentDistributions;
    private final List<FacultyWorkloadSummaryDto> topLoadedFaculty;
    private final List<UnallocatedSubjectDto> unallocatedSubjects;

    public DashboardOverviewDto(
            String academicYear,
            long activeFacultyCount,
            long departmentCount,
            long totalSubjectsCount,
            long allocatedDistinctSubjectsCount,
            double avgUtilizationPct,
            long overloadedFacultyCount,
            long totalUnallocatedSubjectsCount,
            List<DepartmentReportRowDto> departmentDistributions,
            List<FacultyWorkloadSummaryDto> topLoadedFaculty,
            List<UnallocatedSubjectDto> unallocatedSubjects) {
        this.academicYear = academicYear;
        this.activeFacultyCount = activeFacultyCount;
        this.departmentCount = departmentCount;
        this.totalSubjectsCount = totalSubjectsCount;
        this.allocatedDistinctSubjectsCount = allocatedDistinctSubjectsCount;
        this.avgUtilizationPct = avgUtilizationPct;
        this.overloadedFacultyCount = overloadedFacultyCount;
        this.totalUnallocatedSubjectsCount = totalUnallocatedSubjectsCount;
        this.departmentDistributions = departmentDistributions == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(departmentDistributions);
        this.topLoadedFaculty = topLoadedFaculty == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(topLoadedFaculty);
        this.unallocatedSubjects = unallocatedSubjects == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(unallocatedSubjects);
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public long getActiveFacultyCount() {
        return activeFacultyCount;
    }

    public long getDepartmentCount() {
        return departmentCount;
    }

    public long getTotalSubjectsCount() {
        return totalSubjectsCount;
    }

    public long getAllocatedDistinctSubjectsCount() {
        return allocatedDistinctSubjectsCount;
    }

    public double getAvgUtilizationPct() {
        return avgUtilizationPct;
    }

    public long getOverloadedFacultyCount() {
        return overloadedFacultyCount;
    }

    public long getTotalUnallocatedSubjectsCount() {
        return totalUnallocatedSubjectsCount;
    }

    public List<DepartmentReportRowDto> getDepartmentDistributions() {
        return departmentDistributions;
    }

    public List<FacultyWorkloadSummaryDto> getTopLoadedFaculty() {
        return topLoadedFaculty;
    }

    public List<UnallocatedSubjectDto> getUnallocatedSubjects() {
        return unallocatedSubjects;
    }
}
