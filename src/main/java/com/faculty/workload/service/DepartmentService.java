package com.faculty.workload.service;

import com.faculty.workload.dto.DepartmentForm;
import com.faculty.workload.dto.DepartmentSummaryDto;
import com.faculty.workload.model.Department;

import java.util.List;

/**
 * Service contract for academic department management and institutional delete safeguards.
 */
public interface DepartmentService {

    /**
     * Retrieves departments with faculty and subject counts, supporting search and allowlisted sorting.
     *
     * @param keyword optional filter matching code, name, or HOD
     * @param sortBy  sort key
     * @param sortDir sort direction ({@code asc} or {@code desc})
     * @return list of matching department summaries
     */
    List<DepartmentSummaryDto> listDepartments(String keyword, String sortBy, String sortDir);

    /**
     * Retrieves all departments ordered by code for select dropdown controls.
     *
     * @return ordered department entities
     */
    List<Department> listAllForDropdown();

    /**
     * Retrieves a department summary projection with current faculty and subject counts.
     *
     * @param id department primary key
     * @return department summary projection
     */
    DepartmentSummaryDto getDepartmentDetail(Long id);

    /**
     * Retrieves a department pre-populated into an edit form DTO.
     *
     * @param id department primary key
     * @return populated {@link DepartmentForm}
     */
    DepartmentForm getFormForEdit(Long id);

    /**
     * Counts all departments, faculty, and subjects for the top KPI summary strip.
     *
     * @return array of {@code [totalDepartments, totalFaculty, totalSubjects]}
     */
    long[] getOverviewCounts();

    /**
     * Creates a new academic department after enforcing uniqueness constraints.
     *
     * @param form validated form payload
     * @return generated department ID
     */
    Long createDepartment(DepartmentForm form);

    /**
     * Updates an existing academic department after enforcing uniqueness constraints.
     *
     * @param id   target department ID
     * @param form validated form payload
     */
    void updateDepartment(Long id, DepartmentForm form);

    /**
     * Deletes a department only if no faculty or subject records reference it.
     *
     * @param id target department ID
     * @return deleted department code/name label for confirmation messaging
     */
    String deleteDepartment(Long id);
}
