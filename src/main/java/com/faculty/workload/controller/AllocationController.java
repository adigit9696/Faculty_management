package com.faculty.workload.controller;

import com.faculty.workload.dto.AllocationListItemDto;
import com.faculty.workload.dto.AllocationSearchCriteria;
import com.faculty.workload.dto.AvailableSubjectOptionDto;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.GuidedAllocationForm;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectForm;
import com.faculty.workload.exception.AllocationConflictException;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.exception.WorkloadLimitExceededException;
import com.faculty.workload.model.Department;
import com.faculty.workload.service.AllocationService;
import com.faculty.workload.service.DepartmentService;
import com.faculty.workload.service.SubjectService;
import com.faculty.workload.service.WorkloadService;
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

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spring MVC controller managing the streamlined Subject Assignment workspace,
 * Course Allocations directory, faculty reassignments, and allocation removals.
 */
@Controller
@RequestMapping("/allocations")
public class AllocationController {

    private static final List<String> SECTIONS = List.of("A", "B", "C", "D");

    private final AllocationService allocationService;
    private final WorkloadService workloadService;
    private final DepartmentService departmentService;
    private final SubjectService subjectService;

    public AllocationController(
            AllocationService allocationService,
            WorkloadService workloadService,
            DepartmentService departmentService,
            SubjectService subjectService) {
        this.allocationService = allocationService;
        this.workloadService = workloadService;
        this.departmentService = departmentService;
        this.subjectService = subjectService;
    }

    /**
     * Renders the searchable, filterable, sortable, paginated Course Allocations directory
     * matching Stitch screen {@code 10-allocation-list}.
     *
     * @param criteria search, filter, sort, and page parameters
     * @param model    Spring MVC model
     * @return view {@code allocation/list}
     */
    @GetMapping
    public String list(@ModelAttribute("criteria") AllocationSearchCriteria criteria, Model model) {
        PagedResult<AllocationListItemDto> result = allocationService.searchAllocations(criteria);

        Map<String, Object> queryParams = new LinkedHashMap<>();
        queryParams.put("keyword", criteria.getKeyword());
        queryParams.put("academicYear", criteria.getAcademicYear());
        queryParams.put("departmentId", criteria.getDepartmentId());
        queryParams.put("facultyId", criteria.getFacultyId());
        queryParams.put("sortBy", criteria.getSortBy());
        queryParams.put("sortDir", criteria.getSortDir());

        Map<String, Object> filterOnlyParams = new LinkedHashMap<>();
        filterOnlyParams.put("keyword", criteria.getKeyword());
        filterOnlyParams.put("academicYear", criteria.getAcademicYear());
        filterOnlyParams.put("departmentId", criteria.getDepartmentId());
        filterOnlyParams.put("facultyId", criteria.getFacultyId());

        String targetYear = criteria.getAcademicYear() != null
                ? criteria.getAcademicYear()
                : workloadService.getDefaultAcademicYear();

        model.addAttribute("pageTitle", "Course Allocations");
        model.addAttribute("activeNav", "allocations");
        model.addAttribute("breadcrumbCurrent", "Allocations");
        model.addAttribute("result", result);
        model.addAttribute("paginationQuerySuffix", PaginationUtil.buildQuerySuffix(queryParams));
        model.addAttribute("filterQuerySuffix", PaginationUtil.buildQuerySuffix(filterOnlyParams));
        model.addAttribute("departments", departmentService.listAllForDropdown());
        model.addAttribute("academicYears", allocationService.listAcademicYearOptions());
        model.addAttribute("activeFacultyList", workloadService.listAllActiveFacultyWorkloads(targetYear));
        model.addAttribute("targetYearLabel", targetYear);
        return "allocation/list";
    }

    /**
     * Renders the 4-step Guided Subject Allocation flow with live faculty workload impact panel,
     * matching Stitch screens {@code 09-allocation-guided} and {@code 09b-allocation-guided-mobile}.
     *
     * @param academicYear optional academic year selection
     * @param departmentId optional department selection
     * @param facultyId    optional faculty selection
     * @param section      optional section selection (defaults to {@code A})
     * @param subjectId    optional preselected subject ID
     * @param model        Spring MVC model
     * @return view {@code allocation/assign}
     */
    @GetMapping("/assign")
    public String showGuidedForm(
            @RequestParam(value = "academicYear", required = false) String academicYear,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            @RequestParam(value = "section", defaultValue = "A") String section,
            @RequestParam(value = "subjectId", required = false) Long subjectId,
            Model model) {
        GuidedAllocationForm form = new GuidedAllocationForm();
        form.setAcademicYear((academicYear == null || academicYear.isBlank())
                ? workloadService.getDefaultAcademicYear()
                : academicYear.trim());
        form.setDepartmentId(departmentId);
        form.setFacultyId(facultyId);
        form.setSection(section);
        form.setSubjectId(subjectId);

        populateGuidedModel(form, model);
        model.addAttribute("allocationForm", form);
        return "allocation/assign";
    }

    /**
     * Validates and commits a course allocation transactionally, enforcing uniqueness
     * and configured workload capacity limits.
     *
     * @param form          bound guided allocation payload
     * @param bindingResult validation state
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return PRG redirect on success, or re-rendered guided flow with clear error callout
     */
    @PostMapping("/assign")
    public String assign(
            @Valid @ModelAttribute("allocationForm") GuidedAllocationForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttrs,
            Model model) {
        if (bindingResult.hasErrors()) {
            populateGuidedModel(form, model);
            return "allocation/assign";
        }
        try {
            allocationService.assignSubject(form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Subject assigned successfully for Section " + form.getSection()
                            + " (AY " + form.getAcademicYear() + ").");
            redirectAttrs.addAttribute("academicYear", form.getAcademicYear());
            redirectAttrs.addAttribute("departmentId", form.getDepartmentId());
            redirectAttrs.addAttribute("facultyId", form.getFacultyId());
            redirectAttrs.addAttribute("section", form.getSection());
            return "redirect:/allocations/assign";
        } catch (WorkloadLimitExceededException | AllocationConflictException ex) {
            model.addAttribute("policyErrorMessage", ex.getMessage());
            populateGuidedModel(form, model);
            return "allocation/assign";
        }
    }

    /**
     * Reassigns an existing allocation to another active faculty member inside a transaction.
     *
     * @param id              target allocation ID
     * @param newFacultyId    receiving faculty member ID
     * @param redirectTo      origin page hint ({@code faculty}, {@code assign}, or {@code list})
     * @param sourceFacultyId faculty profile ID when triggered from {@code faculty/detail} or {@code allocation/assign}
     * @param departmentId    selected department ID when triggered from {@code allocation/assign}
     * @param academicYear    selected academic year when triggered from {@code allocation/assign}
     * @param section         selected section when triggered from {@code allocation/assign}
     * @param redirectAttrs   PRG flash attributes
     * @return PRG redirect to origin screen
     */
    @PostMapping("/{id}/reassign")
    public String reassign(
            @PathVariable("id") Long id,
            @RequestParam("newFacultyId") Long newFacultyId,
            @RequestParam(value = "redirectTo", defaultValue = "list") String redirectTo,
            @RequestParam(value = "sourceFacultyId", required = false) Long sourceFacultyId,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "academicYear", required = false) String academicYear,
            @RequestParam(value = "section", required = false) String section,
            RedirectAttributes redirectAttrs) {
        try {
            String summary = allocationService.reassignAllocation(id, newFacultyId);
            redirectAttrs.addFlashAttribute("successMessage", summary + ".");
        } catch (WorkloadLimitExceededException | AllocationConflictException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttrs.addFlashAttribute("blockingErrorBanner", ex.getMessage());
        }
        return resolveMutationRedirect(redirectTo, sourceFacultyId, departmentId, academicYear, section, redirectAttrs);
    }

    /**
     * Removes an existing course allocation inside a transaction.
     *
     * @param id            target allocation ID
     * @param redirectTo    origin page hint ({@code faculty}, {@code assign}, or {@code list})
     * @param facultyId     faculty profile ID when triggered from {@code faculty/detail} or {@code allocation/assign}
     * @param departmentId  selected department ID when triggered from {@code allocation/assign}
     * @param academicYear  selected academic year when triggered from {@code allocation/assign}
     * @param section       selected section when triggered from {@code allocation/assign}
     * @param redirectAttrs PRG flash attributes
     * @return PRG redirect to origin screen
     */
    @PostMapping("/{id}/delete")
    public String remove(
            @PathVariable("id") Long id,
            @RequestParam(value = "redirectTo", defaultValue = "list") String redirectTo,
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "academicYear", required = false) String academicYear,
            @RequestParam(value = "section", required = false) String section,
            RedirectAttributes redirectAttrs) {
        String removedSummary = allocationService.removeAllocation(id);
        redirectAttrs.addFlashAttribute("successMessage",
                "Allocation removed: " + removedSummary + ".");
        return resolveMutationRedirect(redirectTo, facultyId, departmentId, academicYear, section, redirectAttrs);
    }

    private String resolveMutationRedirect(
            String redirectTo,
            Long facultyId,
            Long departmentId,
            String academicYear,
            String section,
            RedirectAttributes redirectAttrs) {
        if ("faculty".equalsIgnoreCase(redirectTo) && facultyId != null) {
            return "redirect:/faculty/" + facultyId;
        }
        if ("assign".equalsIgnoreCase(redirectTo)) {
            if (academicYear != null && !academicYear.isBlank()) {
                redirectAttrs.addAttribute("academicYear", academicYear);
            }
            if (departmentId != null) {
                redirectAttrs.addAttribute("departmentId", departmentId);
            }
            if (facultyId != null) {
                redirectAttrs.addAttribute("facultyId", facultyId);
            }
            if (section != null && !section.isBlank()) {
                redirectAttrs.addAttribute("section", section);
            }
            return "redirect:/allocations/assign";
        }
        return "redirect:/allocations";
    }

    private void populateGuidedModel(GuidedAllocationForm form, Model model) {
        String year = (form.getAcademicYear() == null || form.getAcademicYear().isBlank())
                ? workloadService.getDefaultAcademicYear()
                : form.getAcademicYear();
        form.setAcademicYear(year);
        if (form.getSection() == null || form.getSection().isBlank()) {
            form.setSection("A");
        }

        SubjectForm focusedSubject = null;
        if (form.getSubjectId() != null) {
            try {
                focusedSubject = subjectService.getFormForEdit(form.getSubjectId());
                if (form.getDepartmentId() == null) {
                    form.setDepartmentId(focusedSubject.getDepartmentId());
                }
            } catch (ResourceNotFoundException ignored) {
                form.setSubjectId(null);
            }
        }

        List<Department> departments = departmentService.listAllForDropdown();
        if (form.getDepartmentId() == null && form.getFacultyId() != null) {
            FacultyWorkloadSummaryDto facSummary = workloadService.getFacultyWorkload(form.getFacultyId(), year);
            form.setDepartmentId(facSummary.getDepartmentId());
        }
        if (form.getDepartmentId() == null && !departments.isEmpty()) {
            form.setDepartmentId(departments.get(0).getId());
        }

        List<FacultyWorkloadSummaryDto> deptFaculty = form.getDepartmentId() == null
                ? List.of()
                : workloadService.listActiveDepartmentWorkloads(form.getDepartmentId(), year);

        FacultyWorkloadSummaryDto selectedFaculty = null;
        if (!deptFaculty.isEmpty()) {
            Long currentFacId = form.getFacultyId();
            if (currentFacId != null) {
                selectedFaculty = deptFaculty.stream()
                        .filter(f -> f.getFacultyId().equals(currentFacId))
                        .findFirst()
                        .orElse(null);
            }
            if (selectedFaculty == null && focusedSubject != null) {
                int neededHours = focusedSubject.getComputedTotalWeeklyHours();
                selectedFaculty = deptFaculty.stream()
                        .filter(f -> f.getRemainingHours() >= neededHours)
                        .min(Comparator.comparingDouble(FacultyWorkloadSummaryDto::getUtilizationPct))
                        .orElse(null);
            }
            if (selectedFaculty == null) {
                selectedFaculty = deptFaculty.get(0);
            }
            form.setFacultyId(selectedFaculty.getFacultyId());
        } else {
            form.setFacultyId(null);
        }

        List<AvailableSubjectOptionDto> availableSubjects = allocationService.listGuidedSubjectOptions(
                form.getDepartmentId(),
                year,
                form.getSection(),
                selectedFaculty == null ? null : selectedFaculty.getFacultyId());

        Department selectedDept = departments.stream()
                .filter(d -> d.getId().equals(form.getDepartmentId()))
                .findFirst()
                .orElse(null);

        model.addAttribute("pageTitle", "Assign Subjects");
        model.addAttribute("activeNav", "allocations");
        model.addAttribute("breadcrumbParentLabel", "Allocations");
        model.addAttribute("breadcrumbParentUrl", "/allocations");
        model.addAttribute("breadcrumbCurrent", "Assign Subjects");
        model.addAttribute("academicYears", allocationService.listAcademicYearOptions());
        model.addAttribute("departments", departments);
        model.addAttribute("selectedDepartment", selectedDept);
        model.addAttribute("departmentFaculty", deptFaculty);
        model.addAttribute("selectedFaculty", selectedFaculty);
        model.addAttribute("selectedFacultyAllocations", selectedFaculty == null
                ? List.of()
                : allocationService.listFacultyAllocations(selectedFaculty.getFacultyId(), year));
        model.addAttribute("availableSubjects", availableSubjects);
        model.addAttribute("focusedSubject", focusedSubject);
        model.addAttribute("reassignCandidates", workloadService.listAllActiveFacultyWorkloads(year));
        model.addAttribute("sections", SECTIONS);
        model.addAttribute("blockOverAllocation", workloadService.isOverAllocationBlocked());
        model.addAttribute("underLoadedThreshold", workloadService.getUnderLoadedThreshold());
        model.addAttribute("optimalMaxThreshold", workloadService.getOptimalMaxThreshold());
    }
}
