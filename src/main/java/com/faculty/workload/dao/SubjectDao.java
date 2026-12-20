package com.faculty.workload.dao;

import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectListItemDto;
import com.faculty.workload.dto.SubjectSearchCriteria;
import com.faculty.workload.model.Subject;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for academic subjects/courses ({@code subject} table).
 */
public interface SubjectDao {

    /**
     * Queries a paginated, filtered, and sorted page of catalog subjects paired with allocation status and holder summary.
     *
     * @param criteria sanitized filter, sort, and pagination criteria
     * @return paginated subject items
     */
    PagedResult<SubjectListItemDto> findPage(SubjectSearchCriteria criteria);

    /**
     * Lists all subjects belonging to a given department ordered by semester and subject code.
     *
     * @param departmentId department primary key
     * @return list of department subject projections
     */
    List<SubjectListItemDto> findByDepartmentId(Long departmentId);

    /**
     * Looks up a raw subject entity by primary key.
     *
     * @param id subject primary key
     * @return subject entity if found
     */
    Optional<Subject> findById(Long id);

    /**
     * Checks whether a subject code is already registered to another course.
     *
     * @param subjectCode candidate code
     * @param excludeId   optional subject ID to exclude (during edit)
     * @return {@code true} if duplicate exists
     */
    boolean existsBySubjectCodeExcludingId(String subjectCode, Long excludeId);

    /**
     * Lists descriptive allocation holders (faculty name, employee code, section, academic year)
     * referencing a subject, ordered deterministically for delete-block messages.
     *
     * @param subjectId subject primary key
     * @return list of formatted allocation holder strings (empty if unallocated)
     */
    List<String> findAllocatedHoldersBySubjectId(Long subjectId);

    /**
     * Inserts a new subject and assigns the generated primary key.
     *
     * @param subject entity to persist
     * @return generated primary key
     */
    Long insert(Subject subject);

    /**
     * Updates mutable attributes of an existing subject.
     *
     * @param subject entity containing target ID and updated fields
     * @return affected row count
     */
    int update(Subject subject);

    /**
     * Permanently deletes a subject by primary key.
     *
     * @param id subject primary key
     * @return affected row count
     */
    int deleteById(Long id);
}
