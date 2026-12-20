package com.faculty.workload.dao;

import com.faculty.workload.dto.FacultyDetailDto;
import com.faculty.workload.dto.FacultyListItemDto;
import com.faculty.workload.dto.FacultySearchCriteria;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.model.Faculty;
import com.faculty.workload.model.FacultyStatus;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for faculty members ({@code faculty} table).
 */
public interface FacultyDao {

    /**
     * Queries a paginated, filtered, and sorted page of faculty directory rows
     * paired with assigned weekly hours for the given academic year.
     *
     * @param criteria     sanitized filter, sort, and pagination criteria
     * @param academicYear active academic year used to compute assigned hours
     * @return paginated faculty items
     */
    PagedResult<FacultyListItemDto> findPage(FacultySearchCriteria criteria, String academicYear);

    /**
     * Lists all faculty belonging to a specific department ordered by name.
     *
     * @param departmentId department primary key
     * @param academicYear active academic year used to compute assigned hours
     * @return ordered list of faculty rows
     */
    List<FacultyListItemDto> findByDepartmentId(Long departmentId, String academicYear);

    /**
     * Lists all faculty currently assigned to other departments (for transfer/assignment selectors).
     *
     * @param departmentId excluded department primary key
     * @param academicYear active academic year used to compute assigned hours
     * @return ordered list of faculty outside the target department
     */
    List<FacultyListItemDto> findOutsideDepartment(Long departmentId, String academicYear);

    /**
     * Looks up a raw faculty entity by primary key.
     *
     * @param id faculty primary key
     * @return faculty entity if present
     */
    Optional<Faculty> findById(Long id);

    /**
     * Looks up a full faculty profile joined with department metadata and allocation count.
     *
     * @param id faculty primary key
     * @return profile projection if present
     */
    Optional<FacultyDetailDto> findDetailById(Long id);

    /**
     * Checks whether an employee code is already assigned to another faculty member.
     *
     * @param employeeCode candidate code
     * @param excludeId    optional faculty ID to exclude (during edit)
     * @return {@code true} if duplicate exists
     */
    boolean existsByEmployeeCodeExcludingId(String employeeCode, Long excludeId);

    /**
     * Checks whether an institutional email is already registered to another faculty member.
     *
     * @param email     candidate email
     * @param excludeId optional faculty ID to exclude (during edit)
     * @return {@code true} if duplicate exists
     */
    boolean existsByEmailExcludingId(String email, Long excludeId);

    /**
     * Counts all course allocation rows referencing the specified faculty member.
     *
     * @param facultyId faculty primary key
     * @return number of allocation rows
     */
    int countAllocationsByFacultyId(Long facultyId);

    /**
     * Inserts a new faculty member and assigns the generated primary key.
     *
     * @param faculty entity to persist
     * @return generated primary key
     */
    Long insert(Faculty faculty);

    /**
     * Updates mutable attributes of an existing faculty record.
     *
     * @param faculty entity containing target ID and updated fields
     * @return affected row count
     */
    int update(Faculty faculty);

    /**
     * Updates only the roster availability status ({@code ACTIVE} / {@code INACTIVE}).
     *
     * @param id     faculty primary key
     * @param status new status
     * @return affected row count
     */
    int updateStatus(Long id, FacultyStatus status);

    /**
     * Reassigns a faculty member to a different academic department.
     *
     * @param id           faculty primary key
     * @param departmentId target department primary key
     * @return affected row count
     */
    int updateDepartment(Long id, Long departmentId);

    /**
     * Permanently deletes a faculty row by primary key.
     *
     * @param id faculty primary key
     * @return affected row count
     */
    int deleteById(Long id);
}
