package com.faculty.workload.service.impl;

import com.faculty.workload.dao.ReportDao;
import com.faculty.workload.dto.DepartmentReportRowDto;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyReportRowDto;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.ReportFilterCriteria;
import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.service.ReportService;
import com.faculty.workload.service.WorkloadService;
import com.faculty.workload.util.CsvUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Single-source reporting engine combining JOIN/GROUP BY DAO queries with {@link WorkloadService} math.
 */
@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final ReportDao reportDao;
    private final WorkloadService workloadService;

    public ReportServiceImpl(ReportDao reportDao, WorkloadService workloadService) {
        this.reportDao = reportDao;
        this.workloadService = workloadService;
    }

    @Override
    public FacultyReportResult getFacultyReport(ReportFilterCriteria criteria) {
        ReportFilterCriteria filter = criteria == null ? new ReportFilterCriteria() : criteria;
        String effectiveYear = resolveYearParam(filter.getAcademicYear());
        String displayYear = effectiveYear == null ? "All Years" : effectiveYear;

        List<FacultyWorkloadSnapshot> snapshots = reportDao.findFacultyWorkloadSnapshots(effectiveYear, filter.getDepartmentId());
        Map<Long, List<FacultyAllocatedSubjectDto>> coursesByFaculty =
                reportDao.findAllocatedSubjectsGrouped(effectiveYear, filter.getDepartmentId());

        WorkloadStatus statusFilter = parseStatusFilter(filter.getStatus());

        List<FacultyReportRowDto> rows = snapshots.stream()
                .map(workloadService::toSummaryDto)
                .filter(summary -> statusFilter == null || summary.getWorkloadStatus() == statusFilter)
                .map(summary -> new FacultyReportRowDto(
                        summary,
                        coursesByFaculty.getOrDefault(summary.getFacultyId(), List.of())
                ))
                .sorted(buildFacultyComparator(filter.getSortBy(), filter.getSortDir()))
                .toList();

        int totalSubjects = rows.stream().mapToInt(FacultyReportRowDto::getSubjectsCount).sum();
        int totalL = rows.stream().mapToInt(FacultyReportRowDto::getLectureHours).sum();
        int totalT = rows.stream().mapToInt(FacultyReportRowDto::getTutorialHours).sum();
        int totalP = rows.stream().mapToInt(FacultyReportRowDto::getPracticalHours).sum();
        int totalHours = rows.stream().mapToInt(FacultyReportRowDto::getTotalHours).sum();
        int totalMax = rows.stream().mapToInt(FacultyReportRowDto::getMaxHours).sum();
        double overallUtil = workloadService.calculateUtilizationPct(totalHours, totalMax);

        return new FacultyReportResult(
                displayYear,
                rows,
                rows.size(),
                totalSubjects,
                totalL,
                totalT,
                totalP,
                totalHours,
                totalMax,
                overallUtil
        );
    }

    @Override
    public DepartmentReportResult getDepartmentReport(ReportFilterCriteria criteria) {
        ReportFilterCriteria filter = criteria == null ? new ReportFilterCriteria() : criteria;
        String effectiveYear = resolveYearParam(filter.getAcademicYear());
        String displayYear = effectiveYear == null ? "All Years" : effectiveYear;

        List<ReportDao.DepartmentCatalogMetrics> catalogMetrics =
                reportDao.findDepartmentCatalogMetrics(effectiveYear, filter.getDepartmentId());
        List<FacultyWorkloadSummaryDto> summaries =
                reportDao.findFacultyWorkloadSnapshots(effectiveYear, filter.getDepartmentId())
                        .stream()
                        .map(workloadService::toSummaryDto)
                        .toList();

        Map<Long, List<FacultyWorkloadSummaryDto>> facultyByDept = summaries.stream()
                .collect(Collectors.groupingBy(FacultyWorkloadSummaryDto::getDepartmentId));

        WorkloadStatus statusFilter = parseStatusFilter(filter.getStatus());

        List<DepartmentReportRowDto> rows = catalogMetrics.stream()
                .map(dept -> buildDepartmentRow(dept, facultyByDept.getOrDefault(dept.departmentId(), List.of())))
                .filter(row -> statusFilter == null || row.getHealthStatus() == statusFilter)
                .sorted(buildDepartmentComparator(filter.getSortBy(), filter.getSortDir()))
                .toList();

        int totalFaculty = rows.stream().mapToInt(DepartmentReportRowDto::getFacultyCount).sum();
        int totalCatalogSubjects = rows.stream().mapToInt(DepartmentReportRowDto::getSubjectCount).sum();
        int totalAllocatedSubjects = rows.stream().mapToInt(DepartmentReportRowDto::getAllocatedCount).sum();
        int totalHours = rows.stream().mapToInt(DepartmentReportRowDto::getTotalHours).sum();
        int totalUnder = rows.stream().mapToInt(DepartmentReportRowDto::getUnderLoadedCount).sum();
        int totalOpt = rows.stream().mapToInt(DepartmentReportRowDto::getOptimalCount).sum();
        int totalOver = rows.stream().mapToInt(DepartmentReportRowDto::getOverloadedCount).sum();

        double overallAvgLoad = totalFaculty > 0 ? round1((double) totalHours / totalFaculty) : 0.0;
        double overallAvgUtil = computeMeanUtilization(
                rows.stream().flatMap(r -> facultyByDept.getOrDefault(r.getDepartmentId(), List.of()).stream()).toList());

        return new DepartmentReportResult(
                displayYear,
                rows,
                rows.size(),
                totalFaculty,
                totalCatalogSubjects,
                totalAllocatedSubjects,
                totalHours,
                overallAvgLoad,
                overallAvgUtil,
                percent(totalUnder, totalFaculty),
                percent(totalOpt, totalFaculty),
                percent(totalOver, totalFaculty)
        );
    }

    @Override
    public String exportFacultyReportCsv(ReportFilterCriteria criteria) {
        FacultyReportResult report = getFacultyReport(criteria);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvUtil.joinRow(List.of(
                "Employee Code", "Faculty Name", "Designation", "Department", "Academic Year",
                "Subjects Count", "Lecture Hours", "Tutorial Hours", "Practical Hours",
                "Total Weekly Hours", "Max Weekly Hours", "Utilization %", "Workload Status",
                "Allocated Courses"
        ))).append('\n');

        for (FacultyReportRowDto r : report.rows()) {
            String courseList = r.getAllocatedSubjects().stream()
                    .map(c -> c.getSubjectCode() + " (Sec " + c.getSection() + ", " + c.getTotalHours() + "h)")
                    .collect(Collectors.joining("; "));
            sb.append(CsvUtil.joinRow(List.of(
                    CsvUtil.escapeText(r.getEmployeeCode()),
                    CsvUtil.escapeText(r.getFullName()),
                    CsvUtil.escapeText(r.getDesignation()),
                    CsvUtil.escapeText(r.getDepartmentCode()),
                    CsvUtil.escapeText(report.academicYear()),
                    String.valueOf(r.getSubjectsCount()),
                    String.valueOf(r.getLectureHours()),
                    String.valueOf(r.getTutorialHours()),
                    String.valueOf(r.getPracticalHours()),
                    String.valueOf(r.getTotalHours()),
                    String.valueOf(r.getMaxHours()),
                    String.format(Locale.US, "%.1f", r.getUtilizationPct()),
                    CsvUtil.escapeText(r.getStatus().getLabel()),
                    CsvUtil.escapeText(courseList)
            ))).append('\n');
        }

        sb.append(CsvUtil.joinRow(List.of(
                "TOTAL",
                report.totalFaculty() + " Faculty",
                "",
                "",
                CsvUtil.escapeText(report.academicYear()),
                String.valueOf(report.totalSubjects()),
                String.valueOf(report.totalLectureHours()),
                String.valueOf(report.totalTutorialHours()),
                String.valueOf(report.totalPracticalHours()),
                String.valueOf(report.totalHours()),
                String.valueOf(report.totalMaxHours()),
                String.format(Locale.US, "%.1f", report.overallUtilizationPct()),
                "Aggregate",
                ""
        ))).append('\n');

        return sb.toString();
    }

    @Override
    public String exportDepartmentReportCsv(ReportFilterCriteria criteria) {
        DepartmentReportResult report = getDepartmentReport(criteria);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvUtil.joinRow(List.of(
                "Department Code", "Department Name", "Head of Department", "Academic Year",
                "Faculty Count", "Catalog Subjects", "Allocated Subjects", "Total Weekly Hours",
                "Avg Workload (hrs/faculty)", "Avg Utilization %",
                "Under-loaded %", "Optimal %", "Overloaded %", "Health Status"
        ))).append('\n');

        for (DepartmentReportRowDto r : report.rows()) {
            sb.append(CsvUtil.joinRow(List.of(
                    CsvUtil.escapeText(r.getDepartmentCode()),
                    CsvUtil.escapeText(r.getDepartmentName()),
                    CsvUtil.escapeText(r.getHodName()),
                    CsvUtil.escapeText(report.academicYear()),
                    String.valueOf(r.getFacultyCount()),
                    String.valueOf(r.getSubjectCount()),
                    String.valueOf(r.getAllocatedCount()),
                    String.valueOf(r.getTotalHours()),
                    String.format(Locale.US, "%.1f", r.getAvgWorkloadPerFaculty()),
                    String.format(Locale.US, "%.1f", r.getAvgUtilizationPct()),
                    String.format(Locale.US, "%.1f", r.getUnderLoadedPct()),
                    String.format(Locale.US, "%.1f", r.getOptimalPct()),
                    String.format(Locale.US, "%.1f", r.getOverloadedPct()),
                    CsvUtil.escapeText(r.getHealthStatus().getLabel())
            ))).append('\n');
        }

        sb.append(CsvUtil.joinRow(List.of(
                "TOTAL",
                report.totalDepartments() + " Departments",
                "",
                CsvUtil.escapeText(report.academicYear()),
                String.valueOf(report.totalFaculty()),
                String.valueOf(report.totalCatalogSubjects()),
                String.valueOf(report.totalAllocatedSubjects()),
                String.valueOf(report.totalHours()),
                String.format(Locale.US, "%.1f", report.overallAvgWorkloadPerFaculty()),
                String.format(Locale.US, "%.1f", report.overallAvgUtilizationPct()),
                String.format(Locale.US, "%.1f", report.overallUnderLoadedPct()),
                String.format(Locale.US, "%.1f", report.overallOptimalPct()),
                String.format(Locale.US, "%.1f", report.overallOverloadedPct()),
                "Aggregate"
        ))).append('\n');

        return sb.toString();
    }

    private DepartmentReportRowDto buildDepartmentRow(
            ReportDao.DepartmentCatalogMetrics dept,
            List<FacultyWorkloadSummaryDto> deptFaculty) {
        int facCount = deptFaculty.size();
        int totalHours = deptFaculty.stream().mapToInt(FacultyWorkloadSummaryDto::getAssignedHours).sum();
        int underCount = (int) deptFaculty.stream()
                .filter(f -> f.getWorkloadStatus() == WorkloadStatus.UNDER_LOADED).count();
        int optCount = (int) deptFaculty.stream()
                .filter(f -> f.getWorkloadStatus() == WorkloadStatus.OPTIMAL).count();
        int overCount = (int) deptFaculty.stream()
                .filter(f -> f.getWorkloadStatus() == WorkloadStatus.OVERLOADED).count();

        double avgLoad = facCount > 0 ? round1((double) totalHours / facCount) : 0.0;
        double avgUtil = computeMeanUtilization(deptFaculty);
        double underPct = percent(underCount, facCount);
        double optPct = percent(optCount, facCount);
        double overPct = percent(overCount, facCount);

        WorkloadStatus healthStatus;
        if (overCount > 0) {
            healthStatus = WorkloadStatus.OVERLOADED;
        } else if (facCount == 0 || avgUtil < workloadService.getUnderLoadedThreshold()) {
            healthStatus = WorkloadStatus.UNDER_LOADED;
        } else {
            healthStatus = WorkloadStatus.OPTIMAL;
        }

        return new DepartmentReportRowDto(
                dept.departmentId(),
                dept.departmentCode(),
                dept.departmentName(),
                dept.hodName(),
                facCount,
                dept.totalCatalogSubjects(),
                dept.allocatedDistinctSubjects(),
                totalHours,
                avgLoad,
                avgUtil,
                underCount,
                optCount,
                overCount,
                underPct,
                optPct,
                overPct,
                healthStatus
        );
    }

    private Comparator<FacultyReportRowDto> buildFacultyComparator(String sortBy, String sortDir) {
        String field = sortBy == null ? "utilizationPct" : sortBy;
        Comparator<FacultyReportRowDto> base = switch (field) {
            case "employeeCode" -> Comparator.comparing(FacultyReportRowDto::getEmployeeCode, String.CASE_INSENSITIVE_ORDER);
            case "fullName" -> Comparator.comparing(FacultyReportRowDto::getFullName, String.CASE_INSENSITIVE_ORDER);
            case "department" -> Comparator.comparing(FacultyReportRowDto::getDepartmentCode, String.CASE_INSENSITIVE_ORDER);
            case "subjectsCount" -> Comparator.comparingInt(FacultyReportRowDto::getSubjectsCount);
            case "lectureHours" -> Comparator.comparingInt(FacultyReportRowDto::getLectureHours);
            case "tutorialHours" -> Comparator.comparingInt(FacultyReportRowDto::getTutorialHours);
            case "practicalHours" -> Comparator.comparingInt(FacultyReportRowDto::getPracticalHours);
            case "totalHours" -> Comparator.comparingInt(FacultyReportRowDto::getTotalHours);
            case "maxHours" -> Comparator.comparingInt(FacultyReportRowDto::getMaxHours);
            default -> Comparator.comparingDouble(FacultyReportRowDto::getUtilizationPct);
        };
        Comparator<FacultyReportRowDto> ordered = "asc".equalsIgnoreCase(sortDir) ? base : base.reversed();
        return ordered.thenComparing(FacultyReportRowDto::getEmployeeCode);
    }

    private Comparator<DepartmentReportRowDto> buildDepartmentComparator(String sortBy, String sortDir) {
        String field = sortBy == null ? "code" : sortBy;
        Comparator<DepartmentReportRowDto> base = switch (field) {
            case "departmentName" -> Comparator.comparing(DepartmentReportRowDto::getDepartmentName, String.CASE_INSENSITIVE_ORDER);
            case "facultyCount" -> Comparator.comparingInt(DepartmentReportRowDto::getFacultyCount);
            case "subjectCount" -> Comparator.comparingInt(DepartmentReportRowDto::getSubjectCount);
            case "allocatedCount" -> Comparator.comparingInt(DepartmentReportRowDto::getAllocatedCount);
            case "totalHours" -> Comparator.comparingInt(DepartmentReportRowDto::getTotalHours);
            case "avgWorkload" -> Comparator.comparingDouble(DepartmentReportRowDto::getAvgWorkloadPerFaculty);
            case "overloadedPct" -> Comparator.comparingDouble(DepartmentReportRowDto::getOverloadedPct);
            case "underLoadedPct" -> Comparator.comparingDouble(DepartmentReportRowDto::getUnderLoadedPct);
            default -> Comparator.comparing(DepartmentReportRowDto::getDepartmentCode, String.CASE_INSENSITIVE_ORDER);
        };
        if (sortBy == null || "asc".equalsIgnoreCase(sortDir)) {
            return base.thenComparing(DepartmentReportRowDto::getDepartmentCode);
        }
        return base.reversed().thenComparing(DepartmentReportRowDto::getDepartmentCode);
    }

    private WorkloadStatus parseStatusFilter(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return WorkloadStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String resolveYearParam(String academicYear) {
        if (academicYear == null) {
            return workloadService.getDefaultAcademicYear();
        }
        String trimmed = academicYear.trim();
        if (trimmed.isEmpty() || "ALL".equalsIgnoreCase(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private double computeMeanUtilization(List<FacultyWorkloadSummaryDto> facultyList) {
        if (facultyList.isEmpty()) {
            return 0.0;
        }
        double sum = facultyList.stream().mapToDouble(FacultyWorkloadSummaryDto::getUtilizationPct).sum();
        return round1(sum / facultyList.size());
    }

    private static double percent(int part, int total) {
        return total <= 0 ? 0.0 : round1((part * 100.0) / total);
    }

    private static double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
