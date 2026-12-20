package com.faculty.workload.service;

import com.faculty.workload.dto.AllocationListItemDto;
import com.faculty.workload.dto.AllocationSearchCriteria;
import com.faculty.workload.dto.AvailableSubjectOptionDto;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.GuidedAllocationForm;
import com.faculty.workload.dto.PagedResult;

import java.util.List;

/**
 * Transactional service contract for assigning, reassigning, querying, and removing course allocations.
 */
public interface AllocationService {

    /**
     * Searches and paginates course allocations with computed faculty workload indicators.
     *
     * @param criteria search, filter, sort, and page parameters
     * @return paginated allocation rows
     */
    PagedResult<AllocationListItemDto> searchAllocations(AllocationSearchCriteria criteria);

    /**
     * Lists subjects assigned to a faculty member for a given academic year.
     *
     * @param facultyId    faculty primary key
     * @param academicYear academic year (defaults to configured year if null/blank)
     * @return list of allocated subject details
     */
    List<FacultyAllocatedSubjectDto> listFacultyAllocations(Long facultyId, String academicYear);

    /**
     * Retrieves candidate subjects in the chosen department annotated with section holders and capacity fit.
     *
     * @param departmentId target department primary key
     * @param academicYear academic year
     * @param section      target section (e.g. {@code A})
     * @param facultyId    selected faculty ID (optional; used for projected capacity checks)
     * @return ordered list of candidate subjects
     */
    List<AvailableSubjectOptionDto> listGuidedSubjectOptions(
            Long departmentId,
            String academicYear,
            String section,
            Long facultyId);

    /**
     * Builds the ordered list of selectable academic years combining configured defaults and database values.
     *
     * @return sorted list of academic year labels (e.g. {@code 2026-2027}, {@code 2025-2026}, {@code 2024-2025})
     */
    List<String> listAcademicYearOptions();

    /**
     * Assigns a subject section to an active faculty member inside a single transaction,
     * rejecting duplicate {@code (subject, section, year)} assignments and enforcing weekly capacity.
     *
     * @param form validated guided allocation submission
     * @return generated allocation primary key
     */
    Long assignSubject(GuidedAllocationForm form);

    /**
     * Reassigns an existing allocation to another active faculty member inside a transaction
     * after enforcing target faculty capacity limits.
     *
     * @param allocationId target allocation ID
     * @param newFacultyId receiving faculty ID
     * @return confirmation summary label
     */
    String reassignAllocation(Long allocationId, Long newFacultyId);

    /**
     * Permanently deletes an allocation row inside a transaction.
     *
     * @param allocationId target allocation ID
     * @return confirmation summary label naming the removed subject &amp; faculty
     */
    String removeAllocation(Long allocationId);
}
