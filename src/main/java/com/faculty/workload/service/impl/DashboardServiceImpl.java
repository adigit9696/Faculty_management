package com.faculty.workload.service.impl;

import com.faculty.workload.dao.ReportDao;
import com.faculty.workload.dto.DashboardOverviewDto;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.ReportFilterCriteria;
import com.faculty.workload.dto.UnallocatedSubjectDto;
import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.service.DashboardService;
import com.faculty.workload.service.ReportService;
import com.faculty.workload.service.WorkloadService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Aggregates KPI cards, Chart.js departmental workload bands, Top-5 most loaded faculty,
 * and pending unallocated subjects using {@link ReportService} and {@link WorkloadService}.
 */
@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final int TOP_FACULTY_LIMIT = 5;
    private static final int UNALLOCATED_PREVIEW_LIMIT = 6;

    private final ReportService reportService;
    private final ReportDao reportDao;
    private final WorkloadService workloadService;

    public DashboardServiceImpl(
            ReportService reportService,
            ReportDao reportDao,
            WorkloadService workloadService) {
        this.reportService = reportService;
        this.reportDao = reportDao;
        this.workloadService = workloadService;
    }

    @Override
    public DashboardOverviewDto getOverview(String academicYear) {
        String effectiveYear = (academicYear == null || academicYear.isBlank())
                ? workloadService.getDefaultAcademicYear()
                : academicYear.trim();

        ReportFilterCriteria deptCriteria = new ReportFilterCriteria();
        deptCriteria.setAcademicYear(effectiveYear);
        deptCriteria.setSortBy("code");
        deptCriteria.setSortDir("asc");
        ReportService.DepartmentReportResult deptReport = reportService.getDepartmentReport(deptCriteria);

        List<FacultyWorkloadSummaryDto> activeWorkloads =
                workloadService.listAllActiveFacultyWorkloads(effectiveYear);

        long overloadedCount = activeWorkloads.stream()
                .filter(f -> f.getWorkloadStatus() == WorkloadStatus.OVERLOADED)
                .count();

        List<FacultyWorkloadSummaryDto> top5 = activeWorkloads.stream()
                .sorted(Comparator.comparingDouble(FacultyWorkloadSummaryDto::getUtilizationPct)
                        .reversed()
                        .thenComparing(FacultyWorkloadSummaryDto::getAssignedHours, Comparator.reverseOrder())
                        .thenComparing(FacultyWorkloadSummaryDto::getEmployeeCode))
                .limit(TOP_FACULTY_LIMIT)
                .toList();

        List<UnallocatedSubjectDto> allUnallocated = reportDao.findUnallocatedSubjects(effectiveYear);
        List<UnallocatedSubjectDto> unallocatedPreview = allUnallocated.stream()
                .limit(UNALLOCATED_PREVIEW_LIMIT)
                .toList();

        return new DashboardOverviewDto(
                effectiveYear,
                deptReport.totalFaculty(),
                deptReport.totalDepartments(),
                deptReport.totalCatalogSubjects(),
                deptReport.totalAllocatedSubjects(),
                deptReport.overallAvgUtilizationPct(),
                overloadedCount,
                allUnallocated.size(),
                deptReport.rows(),
                top5,
                unallocatedPreview
        );
    }
}
