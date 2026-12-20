package com.faculty.workload.controller;

import com.faculty.workload.dto.FacultyDetailDto;
import com.faculty.workload.dto.FacultyForm;
import com.faculty.workload.dto.FacultyListItemDto;
import com.faculty.workload.dto.FacultySearchCriteria;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.model.Designation;
import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.service.AllocationService;
import com.faculty.workload.service.DepartmentService;
import com.faculty.workload.service.FacultyService;
import com.faculty.workload.service.WorkloadService;
import com.faculty.workload.util.BindingResultUtil;
import com.faculty.workload.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spring MVC controller managing the Faculty Directory, profile add/edit forms,
 * profile detail views, status activation toggles, and allocation-guarded deletion.
 */
@Controller
@RequestMapping("/faculty")
public class FacultyController {

    private final FacultyService facultyService;
    private final DepartmentService departmentService;
    private final AllocationService allocationService;
    private final WorkloadService workloadService;

    public FacultyController(
            FacultyService facultyService,
            DepartmentService departmentService,
            AllocationService allocationService,
            WorkloadService workloadService) {
        this.facultyService = facultyService;
        this.departmentService = departmentService;
        this.allocationService = allocationService;
        this.workloadService = workloadService;
    }

    /**
     * Renders the searchable, filterable, sortable, paginated Faculty Directory
     * matching Stitch screens {@code 03-faculty-list} and {@code 03b-faculty-list-mobile}.
     *
     * @param criteria filter, sort, and page parameters
     * @param model    Spring MVC model
     * @return view {@code faculty/list}
     */
    @GetMapping
    public String list(@ModelAttribute("criteria") FacultySearchCriteria criteria, Model model) {
        PagedResult<FacultyListItemDto> pageResult = facultyService.searchFaculty(criteria);

        Map<String, Object> queryParams = new LinkedHashMap<>();
        queryParams.put("keyword", criteria.getKeyword());
        queryParams.put("departmentId", criteria.getDepartmentId());
        queryParams.put("designation", criteria.getDesignation());
        queryParams.put("status", criteria.getStatus());
        queryParams.put("sortBy", criteria.getSortBy());
        queryParams.put("sortDir", criteria.getSortDir());

        Map<String, Object> filterOnlyParams = new LinkedHashMap<>();
        filterOnlyParams.put("keyword", criteria.getKeyword());
        filterOnlyParams.put("departmentId", criteria.getDepartmentId());
        filterOnlyParams.put("designation", criteria.getDesignation());
        filterOnlyParams.put("status", criteria.getStatus());

        model.addAttribute("pageTitle", "Faculty Directory");
        model.addAttribute("activeNav", "faculty");
        model.addAttribute("breadcrumbCurrent", "Faculty");
        model.addAttribute("result", pageResult);
        model.addAttribute("paginationQuerySuffix", PaginationUtil.buildQuerySuffix(queryParams));
        model.addAttribute("filterQuerySuffix", PaginationUtil.buildQuerySuffix(filterOnlyParams));
        populateFilterOptions(model);
        return "faculty/list";
    }

    /**
     * Renders the Add Faculty form, optionally pre-selecting a target department.
     *
     * @param departmentId optional preselected department primary key
     * @param returnTo     optional origin hint ({@code department} or {@code list})
     * @param model        Spring MVC model
     * @return view {@code faculty/form}
     */
    @GetMapping("/new")
    public String showCreateForm(
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "returnTo", required = false) String returnTo,
            Model model) {
        if (!model.containsAttribute("facultyForm")) {
            FacultyForm form = new FacultyForm();
            form.setDepartmentId(departmentId);
            form.setJoiningDate(LocalDate.now());
            form.setMaxWeeklyHours(18);
            form.setStatus(FacultyStatus.ACTIVE);
            model.addAttribute("facultyForm", form);
        }
        model.addAttribute("returnTo", returnTo);
        model.addAttribute("preselectedDeptId", departmentId);
        populateFormChrome(model, false, null);
        return "faculty/form";
    }

    /**
     * Validates and persists a new faculty member.
     *
     * @param form          submitted faculty profile
     * @param bindingResult validation state
     * @param returnTo      optional origin hint ({@code department} or {@code list})
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return redirect to origin or faculty profile on success, or re-rendered form preserving inputs on error
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("facultyForm") FacultyForm form,
            BindingResult bindingResult,
            @RequestParam(value = "returnTo", required = false) String returnTo,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("returnTo", returnTo);
            model.addAttribute("preselectedDeptId", form.getDepartmentId());
            populateFormChrome(model, false, null);
            return "faculty/form";
        }
        try {
            Long id = facultyService.createFaculty(form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Faculty member " + form.getFullName() + " (" + form.getEmployeeCode() + ") added successfully.");
            if ("department".equalsIgnoreCase(returnTo) && form.getDepartmentId() != null) {
                return "redirect:/departments/" + form.getDepartmentId();
            }
            return "redirect:/faculty/" + id;
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            model.addAttribute("returnTo", returnTo);
            model.addAttribute("preselectedDeptId", form.getDepartmentId());
            populateFormChrome(model, false, null);
            return "faculty/form";
        }
    }

    /**
     * Renders the Faculty Detail profile page matching Stitch screen {@code 05-faculty-detail},
     * populated with live {@link WorkloadService} metrics and allocated courses.
     *
     * @param id           faculty primary key
     * @param academicYear optional academic year filter
     * @param model        Spring MVC model
     * @return view {@code faculty/detail}
     */
    @GetMapping("/{id}")
    public String detail(
            @PathVariable("id") Long id,
            @RequestParam(value = "academicYear", required = false) String academicYear,
            Model model) {
        String selectedYear = (academicYear == null || academicYear.isBlank())
                ? workloadService.getDefaultAcademicYear()
                : academicYear.trim();
        FacultyDetailDto detail = facultyService.getFacultyDetail(id);
        FacultyWorkloadSummaryDto workload = workloadService.getFacultyWorkload(id, selectedYear);

        model.addAttribute("pageTitle", detail.getFullName());
        model.addAttribute("activeNav", "faculty");
        model.addAttribute("breadcrumbParentLabel", "Faculty");
        model.addAttribute("breadcrumbParentUrl", "/faculty");
        model.addAttribute("breadcrumbCurrent", detail.getFullName());
        model.addAttribute("faculty", detail);
        model.addAttribute("workload", workload);
        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("academicYears", allocationService.listAcademicYearOptions());
        model.addAttribute("allocatedSubjects", allocationService.listFacultyAllocations(id, selectedYear));
        model.addAttribute("reassignCandidates", workloadService.listAllActiveFacultyWorkloads(selectedYear));
        model.addAttribute("departments", departmentService.listAllForDropdown());
        return "faculty/detail";
    }

    /**
     * Renders the Edit Faculty form pre-populated with existing attributes.
     *
     * @param id    faculty primary key
     * @param model Spring MVC model
     * @return view {@code faculty/form}
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        FacultyForm form = facultyService.getFormForEdit(id);
        model.addAttribute("facultyForm", form);
        populateFormChrome(model, true, form.getFullName());
        return "faculty/form";
    }

    /**
     * Validates and updates an existing faculty profile.
     *
     * @param id            target faculty ID
     * @param form          bound payload
     * @param bindingResult validation state
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return redirect to faculty profile on success, or re-rendered form preserving inputs on error
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("facultyForm") FacultyForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormChrome(model, true, form.getFullName());
            return "faculty/form";
        }
        try {
            facultyService.updateFaculty(id, form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Profile for " + form.getFullName() + " updated successfully.");
            return "redirect:/faculty/" + id;
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            populateFormChrome(model, true, form.getFullName());
            return "faculty/form";
        }
    }

    /**
     * Safely toggles roster availability between {@code ACTIVE} and {@code INACTIVE}.
     *
     * @param id            target faculty ID
     * @param redirectTo    origin screen ({@code detail} or {@code list})
     * @param redirectAttrs PRG flash attributes
     * @return PRG redirect
     */
    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(
            @PathVariable("id") Long id,
            @RequestParam(value = "redirectTo", defaultValue = "list") String redirectTo,
            RedirectAttributes redirectAttrs) {
        FacultyStatus nextStatus = facultyService.toggleStatus(id);
        redirectAttrs.addFlashAttribute("successMessage",
                "Faculty roster status updated to " + nextStatus.getLabel() + ".");
        return "detail".equalsIgnoreCase(redirectTo) ? "redirect:/faculty/" + id : "redirect:/faculty";
    }

    /**
     * Reassigns a faculty member to a different academic department in one click.
     *
     * @param id                 target faculty primary key
     * @param departmentId       destination department ID
     * @param redirectTo         origin page ({@code list}, {@code detail}, or {@code department})
     * @param sourceDepartmentId originating department ID when triggered from a department workspace
     * @param redirectAttrs      PRG flash attributes
     * @return PRG redirect to the origin view
     */
    @PostMapping("/{id}/assign-department")
    public String assignDepartment(
            @PathVariable("id") Long id,
            @RequestParam("departmentId") Long departmentId,
            @RequestParam(value = "redirectTo", defaultValue = "list") String redirectTo,
            @RequestParam(value = "sourceDepartmentId", required = false) Long sourceDepartmentId,
            RedirectAttributes redirectAttrs) {
        String message = facultyService.assignDepartment(id, departmentId);
        redirectAttrs.addFlashAttribute("successMessage", message + ".");
        if ("detail".equalsIgnoreCase(redirectTo)) {
            return "redirect:/faculty/" + id;
        }
        if ("department".equalsIgnoreCase(redirectTo) && sourceDepartmentId != null) {
            return "redirect:/departments/" + sourceDepartmentId;
        }
        return "redirect:/faculty";
    }

    /**
     * Attempts permanent deletion; blocks gracefully when course allocations reference the faculty member.
     *
     * @param id            target faculty ID
     * @param redirectTo    origin screen ({@code detail} or {@code list})
     * @param redirectAttrs PRG flash attributes
     * @return PRG redirect
     */
    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable("id") Long id,
            @RequestParam(value = "redirectTo", defaultValue = "list") String redirectTo,
            RedirectAttributes redirectAttrs) {
        try {
            String deletedLabel = facultyService.deleteFaculty(id);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Faculty member " + deletedLabel + " deleted permanently.");
            return "redirect:/faculty";
        } catch (ReferentialIntegrityException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
            return "detail".equalsIgnoreCase(redirectTo) ? "redirect:/faculty/" + id : "redirect:/faculty";
        }
    }

    private void populateFilterOptions(Model model) {
        model.addAttribute("departments", departmentService.listAllForDropdown());
        model.addAttribute("designations", Designation.values());
        model.addAttribute("statuses", FacultyStatus.values());
    }

    private void populateFormChrome(Model model, boolean editMode, String facultyName) {
        model.addAttribute("pageTitle", editMode ? "Edit Faculty Member" : "Add Faculty Member");
        model.addAttribute("activeNav", "faculty");
        model.addAttribute("breadcrumbParentLabel", "Faculty");
        model.addAttribute("breadcrumbParentUrl", "/faculty");
        model.addAttribute("breadcrumbCurrent", editMode
                ? (facultyName != null && !facultyName.isBlank() ? "Edit " + facultyName : "Edit Faculty")
                : "Add Faculty");
        model.addAttribute("maxJoiningDate", LocalDate.now().toString());
        populateFilterOptions(model);
    }
}
