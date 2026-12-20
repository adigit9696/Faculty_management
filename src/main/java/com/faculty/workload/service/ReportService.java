package com.faculty.workload.service;

import com.faculty.workload.dto.DepartmentReportRowDto;
import com.faculty.workload.dto.FacultyReportRowDto;
import com.faculty.workload.dto.ReportFilterCriteria;

import java.util.List;

/**
 * Reporting and CSV export contract powered by single-source {@link WorkloadService}.
 */
public interface ReportService {

    /**
     * Aggregated result wrapper for the Faculty-Wise Workload Report.
     */
    record FacultyReportResult(
            String academicYear,
            List<FacultyReportRowDto> rows,
            int totalFaculty,
            int totalSubjects,
            int totalLectureHours,
            int totalTutorialHours,
            int totalPracticalHours,
            int totalHours,
            int totalMaxHours,
            double overallUtilizationPct
    ) {
    }

    /**
     * Aggregated result wrapper for the Department-Wise Workload Report.
     */
    record DepartmentReportResult(
            String academicYear,
            List<DepartmentReportRowDto> rows,
            int totalDepartments,
            int totalFaculty,
            int totalCatalogSubjects,
            int totalAllocatedSubjects,
            int totalHours,
            double overallAvgWorkloadPerFaculty,
            double overallAvgUtilizationPct,
            double overallUnderLoadedPct,
            double overallOptimalPct,
            double overallOverloadedPct
    ) {
    }

    /**
     * Generates the Faculty-Wise Workload Report with zero N+1 drill-downs, filtering, sorting, and totals.
     *
     * @param criteria filter and sort parameters
     * @return calculated faculty report result
     */
    FacultyReportResult getFacultyReport(ReportFilterCriteria criteria);

    /**
     * Generates the Department-Wise Workload Report with averages, headcount distribution %, sorting, and totals.
     *
     * @param criteria filter and sort parameters
     * @return calculated department report result
     */
    DepartmentReportResult getDepartmentReport(ReportFilterCriteria criteria);

    /**
     * Exports the currently filtered Faculty-Wise Workload Report as RFC 4180 CSV.
     *
     * @param criteria active report filters and sort parameters
     * @return CSV text content
     */
    String exportFacultyReportCsv(ReportFilterCriteria criteria);

    /**
     * Exports the currently filtered Department-Wise Workload Report as RFC 4180 CSV.
     *
     * @param criteria active report filters and sort parameters
     * @return CSV text content
     */
    String exportDepartmentReportCsv(ReportFilterCriteria criteria);
}
