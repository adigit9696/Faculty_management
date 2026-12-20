package com.faculty.workload.controller;

import com.faculty.workload.dto.DashboardOverviewDto;
import com.faculty.workload.service.AllocationService;
import com.faculty.workload.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Primary Dashboard controller replacing the Phase 2 shell preview, serving live KPI cards,
 * Chart.js departmental workload distribution, top-5 loaded faculty, and pending courses.
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final AllocationService allocationService;

    public DashboardController(DashboardService dashboardService, AllocationService allocationService) {
        this.dashboardService = dashboardService;
        this.allocationService = allocationService;
    }

    /**
     * Renders the Academic Workload Overview Dashboard matching Stitch screens
     * {@code 02-dashboard-light}, {@code 02b-dashboard-dark}, and {@code 02c-dashboard-mobile}.
     *
     * @param academicYear optional academic year override
     * @param model        Spring MVC view model
     * @return logical view name {@code dashboard/index}
     */
    @GetMapping({ "/", "/home", "/dashboard" })
    public String index(
            @RequestParam(value = "academicYear", required = false) String academicYear,
            Model model) {
        DashboardOverviewDto overview = dashboardService.getOverview(academicYear);

        model.addAttribute("pageTitle", "Academic Workload Overview");
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("breadcrumbCurrent", "Dashboard");
        model.addAttribute("activeAcademicYear", overview.getAcademicYear());
        model.addAttribute("academicYears", allocationService.listAcademicYearOptions());
        model.addAttribute("overview", overview);
        model.addAttribute("loadChartJs", Boolean.TRUE);
        return "dashboard/index";
    }
}
