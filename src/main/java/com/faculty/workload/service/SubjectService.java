package com.faculty.workload.service;

import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectForm;
import com.faculty.workload.dto.SubjectListItemDto;
import com.faculty.workload.dto.SubjectSearchCriteria;

import java.util.List;

/**
 * Service contract for academic course/subject catalog queries, lifecycle persistence, and delete safeguards.
 */
public interface SubjectService {

    /**
     * Queries a paginated, filtered, sorted page of catalog subjects.
     *
     * @param criteria search, filter, sort, and page parameters
     * @return paginated subject projections
     */
    PagedResult<SubjectListItemDto> searchSubjects(SubjectSearchCriteria criteria);

    /**
     * Lists all catalog subjects for a specific department ordered by semester and code.
     *
     * @param departmentId department primary key
     * @return ordered list of subjects in the department
     */
    List<SubjectListItemDto> listByDepartment(Long departmentId);

    /**
     * Retrieves an existing subject pre-populated into an edit form DTO.
     *
     * @param id subject primary key
     * @return populated {@link SubjectForm}
     */
    SubjectForm getFormForEdit(Long id);

    /**
     * Registers a new subject after enforcing department existence, code uniqueness, and hours integrity.
     *
     * @param form validated subject payload
     * @return generated subject primary key
     */
    Long createSubject(SubjectForm form);

    /**
     * Updates an existing subject after enforcing uniqueness and hours integrity rules.
     *
     * @param id   target subject primary key
     * @param form validated subject payload
     */
    void updateSubject(Long id, SubjectForm form);

    /**
     * Deletes a subject only when zero allocations exist; otherwise throws
     * {@link com.faculty.workload.exception.ReferentialIntegrityException} naming every faculty holder.
     *
     * @param id target subject primary key
     * @return formatted label of deleted subject for flash confirmation
     */
    String deleteSubject(Long id);
}
