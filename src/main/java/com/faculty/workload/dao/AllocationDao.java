package com.faculty.workload.dao;

import com.faculty.workload.dto.AllocationSearchCriteria;
import com.faculty.workload.dto.AvailableSubjectOptionDto;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.model.Allocation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for course allocations and raw weekly workload aggregations.
 */
public interface AllocationDao {

    /**
     * Raw allocation directory projection joined with current faculty load before status evaluation.
     */
    record RawAllocationRow(
            Long id,
            Long facultyId,
            String employeeCode,
            String facultyName,
            int facultyAssignedHours,
            int facultyMaxHours,
            Long subjectId,
            String subjectCode,
            String subjectName,
            Long departmentId,
            String departmentCode,
            String departmentName,
            int lectureHours,
            int tutorialHours,
            int practicalHours,
            String academicYear,
            String section,
            LocalDate allocatedOn
    ) {
    }

    /**
     * Queries a paginated, filtered, sorted page of allocation records joined with faculty load sums.
     *
     * @param criteria sanitized query criteria
     * @return paginated raw allocation rows
     */
    PagedResult<RawAllocationRow> findPage(AllocationSearchCriteria criteria);

    /**
     * Looks up a raw allocation entity by primary key.
     *
     * @param id allocation primary key
     * @return allocation entity if found
     */
    Optional<Allocation> findById(Long id);

    /**
     * Aggregates raw L/T/P workload totals for one faculty member in a given academic year.
     *
     * @param facultyId    faculty primary key
     * @param academicYear academic year (e.g. {@code 2025-2026})
     * @return raw workload snapshot if faculty exists
     */
    Optional<FacultyWorkloadSnapshot> findFacultyWorkloadSnapshot(Long facultyId, String academicYear);

    /**
     * Lists active faculty inside a department along with current assigned/max weekly hours.
     *
     * @param departmentId department primary key
     * @param academicYear academic year
     * @return ordered list of faculty workload snapshots
     */
    List<FacultyWorkloadSnapshot> findActiveFacultyWorkloadsByDepartment(Long departmentId, String academicYear);

    /**
     * Lists all active faculty across all departments paired with current assigned/max weekly hours.
     *
     * @param academicYear academic year
     * @return ordered list of faculty workload snapshots
     */
    List<FacultyWorkloadSnapshot> findAllActiveFacultyWorkloads(String academicYear);

    /**
     * Lists every course allocated to a faculty member in the given academic year.
     *
     * @param facultyId    faculty primary key
     * @param academicYear academic year
     * @return list of allocated subjects sorted by subject code and section
     */
    List<FacultyAllocatedSubjectDto> findAllocatedSubjectsByFaculty(Long facultyId, String academicYear);

    /**
     * Lists candidate subjects in a department for the guided flow, annotated with any existing holder
     * for {@code (academicYear, section)} and capacity projections against the selected faculty.
     *
     * @param departmentId        target department primary key
     * @param academicYear        target academic year
     * @param section             target section (e.g. {@code A})
     * @param facultyCurrentHours faculty's currently assigned hours in {@code academicYear}
     * @param facultyMaxHours     faculty's configured max weekly cap
     * @return ordered list of subject options
     */
    List<AvailableSubjectOptionDto> findGuidedSubjectOptions(
            Long departmentId,
            String academicYear,
            String section,
            int facultyCurrentHours,
            int facultyMaxHours);

    /**
     * Returns distinct academic years present in allocations for dropdown selectors.
     *
     * @return ordered list of academic year strings
     */
    List<String> findDistinctAcademicYears();

    /**
     * Finds the formatted name/code of a faculty member already holding {@code (subjectId, section, academicYear)}.
     *
     * @param subjectId    subject primary key
     * @param section      normalized section code
     * @param academicYear academic year
     * @return formatted holder string if already allocated
     */
    Optional<String> findExistingHolder(Long subjectId, String section, String academicYear);

    /**
     * Acquires a row-level lock ({@code FOR UPDATE}) on a faculty row during write transactions
     * to serialize concurrent workload capacity checks.
     *
     * @param facultyId faculty primary key
     * @return {@code true} if the faculty row exists and was locked
     */
    boolean lockFacultyForUpdate(Long facultyId);

    /**
     * Inserts a new allocation row and assigns its generated primary key.
     *
     * @param allocation entity to insert
     * @return generated primary key
     */
    Long insert(Allocation allocation);

    /**
     * Reassigns an existing allocation to another faculty member and updates the allocation date.
     *
     * @param allocationId allocation primary key
     * @param newFacultyId target faculty primary key
     * @param allocatedOn  reassignment effective date
     * @return affected row count
     */
    int updateFacultyAssignment(Long allocationId, Long newFacultyId, LocalDate allocatedOn);

    /**
     * Deletes an allocation by primary key.
     *
     * @param allocationId allocation primary key
     * @return affected row count
     */
    int deleteById(Long allocationId);
}
