package com.faculty.workload.controller;

import com.faculty.workload.dto.ReportFilterCriteria;
import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.service.AllocationService;
import com.faculty.workload.service.DepartmentService;
import com.faculty.workload.service.ReportService;
import com.faculty.workload.util.PaginationUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spring MVC controller serving Faculty-Wise and Department-Wise workload reports,
 * interactive drill-downs, print views, and RFC 4180 CSV exports.
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final DepartmentService departmentService;
    private final AllocationService allocationService;

    public ReportController(
            ReportService reportService,
            DepartmentService departmentService,
            AllocationService allocationService) {
        this.reportService = reportService;
        this.departmentService = departmentService;
        this.allocationService = allocationService;
    }

    /**
     * Redirects {@code /reports} to the primary Faculty-Wise Workload Report.
     *
     * @return redirect view
     */
    @GetMapping
    public String index() {
        return "redirect:/reports/faculty";
    }

    /**
     * Renders the Faculty-Wise Workload Report with L/T/P totals, expandable course drill-down,
     * filters, sorting, and totals row matching Stitch screen {@code 11-report-faculty-workload}.
     *
     * @param criteria filter and sort parameters
     * @param model    Spring MVC model
     * @return view {@code report/faculty-workload}
     */
    @GetMapping("/faculty")
    public String facultyWorkload(
            @ModelAttribute("criteria") ReportFilterCriteria criteria,
            Model model) {
        ReportService.FacultyReportResult report = reportService.getFacultyReport(criteria);

        model.addAttribute("pageTitle", "Faculty-Wise Workload Report");
        model.addAttribute("activeNav", "reports");
        model.addAttribute("breadcrumbParentLabel", "Workload Reports");
        model.addAttribute("breadcrumbParentUrl", "/reports/faculty");
        model.addAttribute("breadcrumbCurrent", "Faculty-Wise");
        model.addAttribute("report", report);
        model.addAttribute("activeAcademicYear", report.academicYear());
        model.addAttribute("filterQuerySuffix", buildFilterSuffix(criteria, report.academicYear()));
        model.addAttribute("exportQuerySuffix", buildFullSuffix(criteria, report.academicYear()));
        populateSharedFilterOptions(model);
        return "report/faculty-workload";
    }

    /**
     * Exports the currently filtered and sorted Faculty-Wise Workload Report as downloadable CSV.
     *
     * @param criteria active report filter and sort parameters
     * @return CSV file response
     */
    @GetMapping("/faculty/export.csv")
    public ResponseEntity<byte[]> exportFacultyCsv(@ModelAttribute("criteria") ReportFilterCriteria criteria) {
        ReportService.FacultyReportResult report = reportService.getFacultyReport(criteria);
        String csvContent = reportService.exportFacultyReportCsv(criteria);
        String safeYear = sanitizeFilenameToken(report.academicYear());
        return csvDownloadResponse("faculty-workload-report-" + safeYear + ".csv", csvContent);
    }

    /**
     * Renders the Department-Wise Workload Report with faculty/subject totals, average load per faculty,
     * and overload/under-load percentages matching Stitch screen {@code 12-report-department-workload}.
     *
     * @param criteria filter and sort parameters
     * @param model    Spring MVC model
     * @return view {@code report/department-workload}
     */
    @GetMapping("/departments")
    public String departmentWorkload(
            @ModelAttribute("criteria") ReportFilterCriteria criteria,
            Model model) {
        if (criteria.getSortBy() == null) {
            criteria.setSortBy("code");
            criteria.setSortDir("asc");
        }
        ReportService.DepartmentReportResult report = reportService.getDepartmentReport(criteria);

        model.addAttribute("pageTitle", "Department-Wise Workload Report");
        model.addAttribute("activeNav", "reports");
        model.addAttribute("breadcrumbParentLabel", "Workload Reports");
        model.addAttribute("breadcrumbParentUrl", "/reports/departments");
        model.addAttribute("breadcrumbCurrent", "Department-Wise");
        model.addAttribute("report", report);
        model.addAttribute("activeAcademicYear", report.academicYear());
        model.addAttribute("filterQuerySuffix", buildFilterSuffix(criteria, report.academicYear()));
        model.addAttribute("exportQuerySuffix", buildFullSuffix(criteria, report.academicYear()));
        populateSharedFilterOptions(model);
        return "report/department-workload";
    }

    /**
     * Exports the currently filtered and sorted Department-Wise Workload Report as downloadable CSV.
     *
     * @param criteria active report filter and sort parameters
     * @return CSV file response
     */
    @GetMapping("/departments/export.csv")
    public ResponseEntity<byte[]> exportDepartmentCsv(@ModelAttribute("criteria") ReportFilterCriteria criteria) {
        ReportService.DepartmentReportResult report = reportService.getDepartmentReport(criteria);
        String csvContent = reportService.exportDepartmentReportCsv(criteria);
        String safeYear = sanitizeFilenameToken(report.academicYear());
        return csvDownloadResponse("department-workload-report-" + safeYear + ".csv", csvContent);
    }

    private void populateSharedFilterOptions(Model model) {
        model.addAttribute("academicYears", allocationService.listAcademicYearOptions());
        model.addAttribute("departments", departmentService.listAllForDropdown());
        model.addAttribute("statuses", WorkloadStatus.values());
    }

    private String buildFilterSuffix(ReportFilterCriteria criteria, String resolvedYear) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("academicYear", criteria.getAcademicYear() != null ? criteria.getAcademicYear() : resolvedYear);
        params.put("departmentId", criteria.getDepartmentId());
        params.put("status", criteria.getStatus());
        return PaginationUtil.buildQuerySuffix(params);
    }

    private String buildFullSuffix(ReportFilterCriteria criteria, String resolvedYear) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("academicYear", criteria.getAcademicYear() != null ? criteria.getAcademicYear() : resolvedYear);
        params.put("departmentId", criteria.getDepartmentId());
        params.put("status", criteria.getStatus());
        params.put("sortBy", criteria.getSortBy());
        params.put("sortDir", criteria.getSortDir());
        return PaginationUtil.buildQuerySuffix(params);
    }

    private ResponseEntity<byte[]> csvDownloadResponse(String filename, String csvContent) {
        byte[] bytes = csvContent.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .contentLength(bytes.length)
                .body(bytes);
    }

    private String sanitizeFilenameToken(String value) {
        if (value == null || value.isBlank()) {
            return "all";
        }
        return value.replaceAll("[^A-Za-z0-9_-]", "-").toLowerCase();
    }
}
