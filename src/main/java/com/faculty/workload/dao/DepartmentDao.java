package com.faculty.workload.dao;

import com.faculty.workload.dto.DepartmentSummaryDto;
import com.faculty.workload.model.Department;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for academic departments ({@code department} table).
 */
public interface DepartmentDao {

    /**
     * Fetches departments with aggregated faculty and subject counts matching optional search and allowlisted sort.
     *
     * @param keyword optional search string matching code, name, or HOD name
     * @param sortBy  sort key ({@code code}, {@code name}, {@code hodName}, {@code facultyCount}, {@code subjectCount})
     * @param sortDir sort direction ({@code asc} or {@code desc})
     * @return sorted list of department summaries
     */
    List<DepartmentSummaryDto> findAllSummaries(String keyword, String sortBy, String sortDir);

    /**
     * Fetches all departments ordered by department code for select dropdowns.
     *
     * @return ordered list of departments
     */
    List<Department> findAllOrderByCode();

    /**
     * Looks up a department entity by primary key.
     *
     * @param id department primary key
     * @return department if found
     */
    Optional<Department> findById(Long id);

    /**
     * Looks up a department summary with current faculty and subject counts.
     *
     * @param id department primary key
     * @return summary projection if found
     */
    Optional<DepartmentSummaryDto> findSummaryById(Long id);

    /**
     * Checks whether a department code is already in use by another record.
     *
     * @param code      candidate code
     * @param excludeId optional department ID to exclude (during edit)
     * @return {@code true} if duplicate exists
     */
    boolean existsByCodeExcludingId(String code, Long excludeId);

    /**
     * Checks whether a department name is already in use by another record.
     *
     * @param name      candidate name
     * @param excludeId optional department ID to exclude (during edit)
     * @return {@code true} if duplicate exists
     */
    boolean existsByNameExcludingId(String name, Long excludeId);

    /**
     * Counts all faculty across the institution.
     *
     * @return total faculty rows
     */
    long countAllFaculty();

    /**
     * Counts all subjects across the institution.
     *
     * @return total subject rows
     */
    long countAllSubjects();

    /**
     * Inserts a new department and assigns the generated primary key.
     *
     * @param department department entity to persist
     * @return generated department ID
     */
    Long insert(Department department);

    /**
     * Updates an existing department record.
     *
     * @param department department entity with target ID
     * @return affected row count
     */
    int update(Department department);

    /**
     * Deletes a department by ID.
     *
     * @param id department primary key
     * @return affected row count
     */
    int deleteById(Long id);
}
