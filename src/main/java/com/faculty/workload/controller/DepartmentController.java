package com.faculty.workload.controller;

import com.faculty.workload.dto.DepartmentForm;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.service.DepartmentService;
import com.faculty.workload.service.FacultyService;
import com.faculty.workload.service.SubjectService;
import com.faculty.workload.service.WorkloadService;
import com.faculty.workload.util.BindingResultUtil;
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

/**
 * Spring MVC controller handling academic department directory, department roster/subject workspace,
 * add &amp; edit flows, and safe deletion.
 */
@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final FacultyService facultyService;
    private final SubjectService subjectService;
    private final WorkloadService workloadService;

    public DepartmentController(
            DepartmentService departmentService,
            FacultyService facultyService,
            SubjectService subjectService,
            WorkloadService workloadService) {
        this.departmentService = departmentService;
        this.facultyService = facultyService;
        this.subjectService = subjectService;
        this.workloadService = workloadService;
    }

    /**
     * Renders the split-panel Academic Departments directory matching Stitch screen {@code 06-departments}.
     *
     * @param keyword optional code/name/HOD search filter
     * @param sortBy  sort key
     * @param sortDir sort direction ({@code asc} or {@code desc})
     * @param editId  optional department ID to load into the quick-edit card
     * @param model   Spring MVC model
     * @return view {@code department/list}
     */
    @GetMapping
    public String list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "sortBy", defaultValue = "code") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            @RequestParam(value = "editId", required = false) Long editId,
            Model model) {
        populateDirectoryModel(model, keyword, sortBy, sortDir);
        if (!model.containsAttribute("departmentForm")) {
            DepartmentForm form = editId != null
                    ? departmentService.getFormForEdit(editId)
                    : new DepartmentForm();
            model.addAttribute("departmentForm", form);
        }
        return "department/list";
    }

    /**
     * Renders the Department Workspace showing assigned teachers (with quick transfer) and subjects
     * matching Stitch screen {@code 06b-department-workspace}.
     *
     * @param id    department primary key
     * @param model Spring MVC model
     * @return view {@code department/detail}
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        var department = departmentService.getDepartmentDetail(id);
        model.addAttribute("pageTitle", department.getName());
        model.addAttribute("activeNav", "departments");
        model.addAttribute("breadcrumbParentLabel", "Departments");
        model.addAttribute("breadcrumbParentUrl", "/departments");
        model.addAttribute("breadcrumbCurrent", department.getCode());
        model.addAttribute("department", department);
        model.addAttribute("departmentTeachers", facultyService.listByDepartment(id));
        model.addAttribute("otherTeachers", facultyService.listOutsideDepartment(id));
        model.addAttribute("departmentSubjects", subjectService.listByDepartment(id));
        model.addAttribute("allDepartments", departmentService.listAllForDropdown());
        model.addAttribute("defaultAcademicYear", workloadService.getDefaultAcademicYear());
        return "department/detail";
    }

    /**
     * Assigns/transfers an existing faculty member into this department in one step.
     *
     * @param id            target department ID
     * @param facultyId     teacher ID to transfer into this department
     * @param redirectAttrs PRG flash attributes
     * @return redirect to department workspace
     */
    @PostMapping("/{id}/assign-teacher")
    public String assignTeacher(
            @PathVariable("id") Long id,
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            RedirectAttributes redirectAttrs) {
        if (facultyId == null) {
            redirectAttrs.addFlashAttribute("errorMessage", "Please select a faculty member to assign.");
            return "redirect:/departments/" + id;
        }
        String message = facultyService.assignDepartment(facultyId, id);
        redirectAttrs.addFlashAttribute("successMessage", message + ".");
        return "redirect:/departments/" + id;
    }

    /**
     * Renders the standalone Add Department page.
     *
     * @param model Spring MVC model
     * @return view {@code department/form}
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("departmentForm")) {
            model.addAttribute("departmentForm", new DepartmentForm());
        }
        populateStandaloneFormChrome(model, false);
        return "department/form";
    }

    /**
     * Renders the standalone Edit Department page.
     *
     * @param id    department primary key
     * @param model Spring MVC model
     * @return view {@code department/form}
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("departmentForm", departmentService.getFormForEdit(id));
        populateStandaloneFormChrome(model, true);
        return "department/form";
    }

    /**
     * Validates and creates a new academic department.
     *
     * @param form          bound department payload
     * @param bindingResult validation state
     * @param returnView    origin view ({@code list} split-panel or {@code form})
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return redirect on success, or re-rendered origin form preserving inputs on error
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("departmentForm") DepartmentForm form,
            BindingResult bindingResult,
            @RequestParam(value = "returnView", defaultValue = "list") String returnView,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            return handleFormFailure(returnView, false, model);
        }
        try {
            departmentService.createDepartment(form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Department " + form.getCode() + " (" + form.getName() + ") added successfully.");
            return "redirect:/departments";
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            return handleFormFailure(returnView, false, model);
        }
    }

    /**
     * Validates and updates an existing academic department.
     *
     * @param id            target department ID
     * @param form          bound department payload
     * @param bindingResult validation state
     * @param returnView    origin view ({@code list} split-panel or {@code form})
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC model
     * @return redirect on success, or re-rendered origin form preserving inputs on error
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("departmentForm") DepartmentForm form,
            BindingResult bindingResult,
            @RequestParam(value = "returnView", defaultValue = "list") String returnView,
            RedirectAttributes redirectAttrs,
            Model model) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            return handleFormFailure(returnView, true, model);
        }
        try {
            departmentService.updateDepartment(id, form);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Department " + form.getCode() + " updated successfully.");
            return "redirect:/departments";
        } catch (DuplicateResourceException ex) {
            BindingResultUtil.rejectDuplicate(bindingResult, ex);
            return handleFormFailure(returnView, true, model);
        }
    }

    /**
     * Attempts safe deletion of a department; blocks if faculty or subjects remain linked.
     *
     * @param id            target department ID
     * @param redirectAttrs PRG flash attributes
     * @return redirect to {@code /departments}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
        try {
            String deletedLabel = departmentService.deleteDepartment(id);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Department " + deletedLabel + " deleted permanently.");
        } catch (ReferentialIntegrityException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/departments";
    }

    private String handleFormFailure(String returnView, boolean editMode, Model model) {
        if ("form".equalsIgnoreCase(returnView)) {
            populateStandaloneFormChrome(model, editMode);
            return "department/form";
        }
        populateDirectoryModel(model, null, "code", "asc");
        return "department/list";
    }

    private void populateDirectoryModel(Model model, String keyword, String sortBy, String sortDir) {
        String normalizedSortBy = sortBy == null || sortBy.isBlank() ? "code" : sortBy.trim();
        String normalizedSortDir = "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc";
        long[] counts = departmentService.getOverviewCounts();

        model.addAttribute("pageTitle", "Academic Departments");
        model.addAttribute("activeNav", "departments");
        model.addAttribute("breadcrumbCurrent", "Departments");
        model.addAttribute("departments", departmentService.listDepartments(keyword, normalizedSortBy, normalizedSortDir));
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", normalizedSortBy);
        model.addAttribute("sortDir", normalizedSortDir);
        model.addAttribute("totalDepartments", counts[0]);
        model.addAttribute("totalFaculty", counts[1]);
        model.addAttribute("totalSubjects", counts[2]);
    }

    private void populateStandaloneFormChrome(Model model, boolean editMode) {
        model.addAttribute("pageTitle", editMode ? "Edit Department" : "Add Department");
        model.addAttribute("activeNav", "departments");
        model.addAttribute("breadcrumbParentLabel", "Departments");
        model.addAttribute("breadcrumbParentUrl", "/departments");
        model.addAttribute("breadcrumbCurrent", editMode ? "Edit Department" : "Add Department");
    }
}
