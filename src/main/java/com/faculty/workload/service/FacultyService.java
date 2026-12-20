package com.faculty.workload.service;

import com.faculty.workload.dto.FacultyDetailDto;
import com.faculty.workload.dto.FacultyForm;
import com.faculty.workload.dto.FacultyListItemDto;
import com.faculty.workload.dto.FacultySearchCriteria;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.model.FacultyStatus;

import java.util.List;

/**
 * Service contract for faculty directory queries, profile lifecycle management, and delete safety rules.
 */
public interface FacultyService {

    /**
     * Queries a paginated, filtered, sorted page of faculty records enriched with active workload metrics.
     *
     * @param criteria query criteria
     * @return paginated faculty items
     */
    PagedResult<FacultyListItemDto> searchFaculty(FacultySearchCriteria criteria);

    /**
     * Lists all faculty belonging to a given department ordered by status and name.
     *
     * @param departmentId department primary key
     * @return list of department faculty rows with current workload metrics
     */
    List<FacultyListItemDto> listByDepartment(Long departmentId);

    /**
     * Lists all faculty currently belonging to other departments (for transfer/assignment controls).
     *
     * @param departmentId excluded department primary key
     * @return ordered list of faculty outside the given department
     */
    List<FacultyListItemDto> listOutsideDepartment(Long departmentId);

    /**
     * Retrieves full profile details for a faculty member.
     *
     * @param id faculty primary key
     * @return faculty profile projection
     */
    FacultyDetailDto getFacultyDetail(Long id);

    /**
     * Retrieves a faculty record mapped into a mutable {@link FacultyForm}.
     *
     * @param id faculty primary key
     * @return populated form DTO
     */
    FacultyForm getFormForEdit(Long id);

    /**
     * Registers a new faculty member after validating department existence and uniqueness constraints.
     *
     * @param form validated form payload
     * @return generated faculty primary key
     */
    Long createFaculty(FacultyForm form);

    /**
     * Updates an existing faculty profile after validating uniqueness constraints.
     *
     * @param id   target faculty primary key
     * @param form validated form payload
     */
    void updateFaculty(Long id, FacultyForm form);

    /**
     * Toggles roster status between {@link FacultyStatus#ACTIVE} and {@link FacultyStatus#INACTIVE}.
     *
     * @param id target faculty primary key
     * @return resulting {@link FacultyStatus}
     */
    FacultyStatus toggleStatus(Long id);

    /**
     * Assigns or moves a faculty member to a target academic department.
     *
     * @param facultyId    faculty primary key
     * @param departmentId target department primary key
     * @return confirmation summary naming the teacher and destination department
     */
    String assignDepartment(Long facultyId, Long departmentId);

    /**
     * Deletes a faculty member only when zero course allocations exist.
     *
     * @param id target faculty primary key
     * @return display summary of deleted faculty for toast confirmation
     */
    String deleteFaculty(Long id);
}
