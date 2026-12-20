package com.faculty.workload.controller;

import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectForm;
import com.faculty.workload.dto.SubjectListItemDto;
import com.faculty.workload.dto.SubjectSearchCriteria;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.model.SubjectType;
import com.faculty.workload.service.DepartmentService;
import com.faculty.workload.service.SubjectService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spring MVC controller managing the Course &amp; Subject Catalog, L-T-P form editor,
 * and holder-aware delete protection.
 */
@Controller
@RequestMapping("/subjects")
public class SubjectController {

    private static final int[] SEMESTERS = { 1, 2, 3, 4, 5, 6, 7, 8 };

    private final SubjectService subjectService;
    private final DepartmentService departmentService;

    public SubjectController(SubjectService subjectService, DepartmentService departmentService) {
        this.subjectService = subjectService;
        this.departmentService = departmentService;
    }

    /**
     * Renders the searchable, filterable, sortable, paginated Subject Catalog
     * matching Stitch screen {@code 07-subject-list}.
     *
     * @param criteria search, filter, sort, and page parameters
     * @param model    Spring MVC model
     * @return view {@code subject/list}
     */
    @GetMapping
    public String list(@ModelAttribute("criteria") SubjectSearchCriteria criteria, Model model) {
        PagedResult<SubjectListItemDto> result = subjectService.searchSubjects(criteria);

        Map<String, Object> queryParams = new LinkedHashMap<>();
        queryParams.put("keyword", criteria.getKeyword());
        queryParams.put("departmentId", criteria.getDepartmentId());
        queryParams.put("semester", criteria.getSemester());
        queryParams.put("type", criteria.getType());
        queryParams.put("sortBy", criteria.getSortBy());
        queryParams.put("sortDir", criteria.getSortDir());

        Map<String, Object> filterOnlyParams = new LinkedHashMap<>();
        filterOnlyParams.put("keyword", criteria.getKeyword());
        filterOnlyParams.put("departmentId", criteria.getDepartmentId());
        filterOnlyParams.put("semester", criteria.getSemester());
        filterOnlyParams.put("type", criteria.getType());

        model.addAttribute("pageTitle", "Course & Subject Catalog");
        model.addAttribute("activeNav", "subjects");
        model.addAttribute("breadcrumbCurrent", "Subjects");
        model.addAttribute("result", result);
        model.addAttribute("paginationQuerySuffix", PaginationUtil.buildQuerySuffix(queryParams));
        model.addAttribute("filterQuerySuffix", PaginationUtil.buildQuerySuffix(filterOnlyParams));
        populateFilterOptions(model);
        return "subject/list";
    }

    /**
     * Renders the Add Subject form with sticky live L-T-P summary matching Stitch screen {@code 08-subject-form}.
     *
     * @param model Spring MVC model
     * @return view {@code subject/form}
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("subjectForm")) {
            SubjectForm form = new SubjectForm();
            form.setSemester(1);
            form.setCredits(4);
            form.setLectureHours(3);
            form.setTutorialHours(1);
            form.setPracticalHours(0);
            form.setType(SubjectType.THEORY);
            model.addAttribute("subjectForm", form);
        }
        populateFormChrome(model, false, null);
        return "subject/form";
    }

    /**
     * Validates and persists a new subject/course.
     *
     * @param form          bound form payload
     * @param bindingResult Bean Validation state
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return PRG redirect on success, or re-rendered form preserving entered inputs on error
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("subjectForm") SubjectForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            populateFormChrome(model, false, null);
            return "subject/form";
        }
        try {
            subjectService.createSubject(form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Subject " + form.getSubjectCode() + " (" + form.getSubjectName() + ") added successfully.");
            return "redirect:/subjects";
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            populateFormChrome(model, false, null);
            return "subject/form";
        }
    }

    /**
     * Renders the Edit Subject form pre-populated with database values.
     *
     * @param id    subject primary key
     * @param model Spring MVC model
     * @return view {@code subject/form}
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        SubjectForm form = subjectService.getFormForEdit(id);
        model.addAttribute("subjectForm", form);
        populateFormChrome(model, true, form.getSubjectCode());
        return "subject/form";
    }

    /**
     * Validates and updates an existing subject/course.
     *
     * @param id            target subject primary key
     * @param form          bound payload
     * @param bindingResult validation state
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return PRG redirect on success, or re-rendered form preserving entered inputs on error
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("subjectForm") SubjectForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormChrome(model, true, form.getSubjectCode());
            return "subject/form";
        }
        try {
            subjectService.updateSubject(id, form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Subject " + form.getSubjectCode() + " updated successfully.");
            return "redirect:/subjects";
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            populateFormChrome(model, true, form.getSubjectCode());
            return "subject/form";
        }
    }

    /**
     * Safely deletes an unallocated subject, or blocks deletion with a clear message listing faculty holders.
     *
     * @param id            target subject primary key
     * @param redirectAttrs PRG flash attributes
     * @return PRG redirect to {@code /subjects}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
        try {
            String deletedLabel = subjectService.deleteSubject(id);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Subject " + deletedLabel + " deleted permanently.");
        } catch (ReferentialIntegrityException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttrs.addFlashAttribute("blockingErrorBanner", ex.getMessage());
        }
        return "redirect:/subjects";
    }

    private void populateFilterOptions(Model model) {
        model.addAttribute("departments", departmentService.listAllForDropdown());
        model.addAttribute("types", SubjectType.values());
        model.addAttribute("semesters", SEMESTERS);
    }

    private void populateFormChrome(Model model, boolean editMode, String subjectCode) {
        model.addAttribute("pageTitle", editMode ? "Edit Subject / Course" : "Add Subject / Course");
        model.addAttribute("activeNav", "subjects");
        model.addAttribute("breadcrumbParentLabel", "Subjects");
        model.addAttribute("breadcrumbParentUrl", "/subjects");
        model.addAttribute("breadcrumbCurrent", editMode
                ? (subjectCode != null && !subjectCode.isBlank() ? "Edit " + subjectCode : "Edit Subject")
                : "Add Subject");
        populateFilterOptions(model);
    }
}
