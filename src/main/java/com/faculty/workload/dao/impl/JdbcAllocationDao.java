package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.AllocationDao;
import com.faculty.workload.dto.AllocationSearchCriteria;
import com.faculty.workload.dto.AvailableSubjectOptionDto;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.model.Allocation;
import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.model.SubjectType;
import com.faculty.workload.util.PaginationUtil;
import com.faculty.workload.util.SqlHelper;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * JDBC implementation of {@link AllocationDao} backed by {@link NamedParameterJdbcTemplate}
 * with derived workload aggregations, row-level locks, and allowlisted sorting.
 */
@Repository
public class JdbcAllocationDao implements AllocationDao {

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "subject", "s.subject_code",
            "department", "d.code",
            "hours", "total_hours",
            "faculty", "f.full_name",
            "academicYear", "a.academic_year",
            "allocatedOn", "a.allocated_on"
    );

    private static final RowMapper<Allocation> ALLOCATION_ROW_MAPPER = JdbcAllocationDao::mapAllocation;

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcAllocationDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public PagedResult<RawAllocationRow> findPage(AllocationSearchCriteria criteria) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String whereClause = buildFilterClause(criteria, params);

        String countSql = """
                SELECT COUNT(*)
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                JOIN subject s ON s.id = a.subject_id
                JOIN department d ON d.id = s.department_id
                """ + whereClause;

        Long totalObj = namedJdbc.queryForObject(countSql, params, Long.class);
        long totalItems = totalObj != null ? totalObj : 0L;

        int pageSize = Math.max(1, criteria.getSize());
        int safePage = PaginationUtil.clampPage(criteria.getPage(), totalItems, pageSize);
        if (totalItems == 0L) {
            return new PagedResult<>(List.of(), safePage, pageSize, 0L);
        }

        String orderExpr = SORT_COLUMN_MAP.getOrDefault(criteria.getSortBy(), "a.allocated_on");
        String direction = "asc".equalsIgnoreCase(criteria.getSortDir()) ? "ASC" : "DESC";

        StringBuilder dataSql = new StringBuilder("""
                SELECT a.id, a.faculty_id, f.employee_code, f.full_name AS faculty_name,
                       COALESCE(fw.total_assigned, 0) AS faculty_assigned_hours,
                       f.max_weekly_hours AS faculty_max_hours,
                       a.subject_id, s.subject_code, s.subject_name,
                       d.id AS dept_id, d.code AS dept_code, d.name AS dept_name,
                       s.lecture_hours, s.tutorial_hours, s.practical_hours,
                       (s.lecture_hours + s.tutorial_hours + s.practical_hours) AS total_hours,
                       a.academic_year, a.section, a.allocated_on
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                JOIN subject s ON s.id = a.subject_id
                JOIN department d ON d.id = s.department_id
                LEFT JOIN (
                    SELECT a2.faculty_id, a2.academic_year,
                           COALESCE(SUM(s2.lecture_hours + s2.tutorial_hours + s2.practical_hours), 0) AS total_assigned
                    FROM allocation a2
                    JOIN subject s2 ON s2.id = a2.subject_id
                    GROUP BY a2.faculty_id, a2.academic_year
                ) fw ON fw.faculty_id = a.faculty_id AND fw.academic_year = a.academic_year
                """);
        dataSql.append(whereClause)
               .append(" ORDER BY ").append(orderExpr).append(' ').append(direction).append(", a.id DESC ")
               .append("LIMIT :limit OFFSET :offset");

        params.addValue("limit", pageSize);
        params.addValue("offset", PaginationUtil.calculateOffset(safePage, pageSize));

        List<RawAllocationRow> rows = namedJdbc.query(dataSql.toString(), params, (rs, rowNum) -> new RawAllocationRow(
                rs.getLong("id"),
                rs.getLong("faculty_id"),
                rs.getString("employee_code"),
                rs.getString("faculty_name"),
                rs.getInt("faculty_assigned_hours"),
                rs.getInt("faculty_max_hours"),
                rs.getLong("subject_id"),
                rs.getString("subject_code"),
                rs.getString("subject_name"),
                rs.getLong("dept_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                rs.getInt("lecture_hours"),
                rs.getInt("tutorial_hours"),
                rs.getInt("practical_hours"),
                rs.getString("academic_year"),
                rs.getString("section"),
                SqlHelper.toLocalDate(rs.getDate("allocated_on"))
        ));
        return new PagedResult<>(rows, safePage, pageSize, totalItems);
    }

    @Override
    public Optional<Allocation> findById(Long id) {
        String sql = """
                SELECT id, faculty_id, subject_id, academic_year, section, allocated_on, created_at
                FROM allocation
                WHERE id = :id
                """;
        List<Allocation> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), ALLOCATION_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public Optional<FacultyWorkloadSnapshot> findFacultyWorkloadSnapshot(Long facultyId, String academicYear) {
        String sql = """
                SELECT f.id AS faculty_id, f.employee_code, f.full_name, f.designation,
                       f.department_id, d.code AS dept_code, d.name AS dept_name,
                       f.status, f.max_weekly_hours,
                       COUNT(a.id) AS subjects_count,
                       COALESCE(SUM(s.lecture_hours), 0) AS l_hours,
                       COALESCE(SUM(s.tutorial_hours), 0) AS t_hours,
                       COALESCE(SUM(s.practical_hours), 0) AS p_hours
                FROM faculty f
                JOIN department d ON d.id = f.department_id
                LEFT JOIN allocation a
                       ON a.faculty_id = f.id AND a.academic_year = :academicYear
                LEFT JOIN subject s
                       ON s.id = a.subject_id
                WHERE f.id = :facultyId
                GROUP BY f.id, f.employee_code, f.full_name, f.designation,
                         f.department_id, d.code, d.name, f.status, f.max_weekly_hours
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("facultyId", facultyId)
                .addValue("academicYear", academicYear);
        List<FacultyWorkloadSnapshot> rows = namedJdbc.query(sql, params,
                (rs, rowNum) -> mapWorkloadSnapshot(rs, academicYear));
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public List<FacultyWorkloadSnapshot> findActiveFacultyWorkloadsByDepartment(Long departmentId, String academicYear) {
        return queryActiveFacultyWorkloads(departmentId, academicYear);
    }

    @Override
    public List<FacultyWorkloadSnapshot> findAllActiveFacultyWorkloads(String academicYear) {
        return queryActiveFacultyWorkloads(null, academicYear);
    }

    @Override
    public List<FacultyAllocatedSubjectDto> findAllocatedSubjectsByFaculty(Long facultyId, String academicYear) {
        String sql = """
                SELECT a.id AS allocation_id, s.id AS subject_id, s.subject_code, s.subject_name,
                       a.academic_year, a.section, s.semester, s.type,
                       s.lecture_hours, s.tutorial_hours, s.practical_hours,
                       (s.lecture_hours + s.tutorial_hours + s.practical_hours) AS total_hours,
                       a.allocated_on
                FROM allocation a
                JOIN subject s ON s.id = a.subject_id
                WHERE a.faculty_id = :facultyId
                  AND a.academic_year = :academicYear
                ORDER BY s.subject_code ASC, a.section ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("facultyId", facultyId)
                .addValue("academicYear", academicYear);
        return namedJdbc.query(sql, params, (rs, rowNum) -> new FacultyAllocatedSubjectDto(
                rs.getLong("allocation_id"),
                rs.getLong("subject_id"),
                rs.getString("subject_code"),
                rs.getString("subject_name"),
                rs.getString("academic_year"),
                rs.getString("section"),
                rs.getInt("semester"),
                SubjectType.valueOf(rs.getString("type")),
                rs.getInt("lecture_hours"),
                rs.getInt("tutorial_hours"),
                rs.getInt("practical_hours"),
                rs.getInt("total_hours"),
                SqlHelper.toLocalDate(rs.getDate("allocated_on"))
        ));
    }

    @Override
    public List<AvailableSubjectOptionDto> findGuidedSubjectOptions(
            Long departmentId,
            String academicYear,
            String section,
            int facultyCurrentHours,
            int facultyMaxHours) {
        String sql = """
                SELECT s.id, s.subject_code, s.subject_name, s.semester, s.credits,
                       s.lecture_hours, s.tutorial_hours, s.practical_hours,
                       (s.lecture_hours + s.tutorial_hours + s.practical_hours) AS total_hours,
                       s.type,
                       CASE WHEN a.id IS NOT NULL
                            THEN CONCAT(hf.full_name, ' (', hf.employee_code, ')')
                            ELSE NULL
                       END AS existing_holder
                FROM subject s
                LEFT JOIN allocation a
                       ON a.subject_id = s.id
                      AND a.academic_year = :academicYear
                      AND a.section = :section
                LEFT JOIN faculty hf
                       ON hf.id = a.faculty_id
                WHERE s.department_id = :departmentId
                ORDER BY s.semester ASC, s.subject_code ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("departmentId", departmentId)
                .addValue("academicYear", academicYear)
                .addValue("section", section);

        return namedJdbc.query(sql, params, (rs, rowNum) -> {
            int totalSubjectHours = rs.getInt("total_hours");
            int projected = facultyCurrentHours + totalSubjectHours;
            return new AvailableSubjectOptionDto(
                    rs.getLong("id"),
                    rs.getString("subject_code"),
                    rs.getString("subject_name"),
                    rs.getInt("semester"),
                    rs.getInt("credits"),
                    rs.getInt("lecture_hours"),
                    rs.getInt("tutorial_hours"),
                    rs.getInt("practical_hours"),
                    totalSubjectHours,
                    SubjectType.valueOf(rs.getString("type")),
                    rs.getString("existing_holder"),
                    projected > facultyMaxHours,
                    projected
            );
        });
    }

    @Override
    public List<String> findDistinctAcademicYears() {
        String sql = "SELECT DISTINCT academic_year FROM allocation ORDER BY academic_year DESC";
        return namedJdbc.getJdbcOperations().queryForList(sql, String.class);
    }

    @Override
    public Optional<String> findExistingHolder(Long subjectId, String section, String academicYear) {
        String sql = """
                SELECT CONCAT(f.full_name, ' (', f.employee_code, ')') AS holder
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                WHERE a.subject_id = :subjectId
                  AND a.section = :section
                  AND a.academic_year = :academicYear
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("subjectId", subjectId)
                .addValue("section", section)
                .addValue("academicYear", academicYear);
        List<String> rows = namedJdbc.query(sql, params, (rs, rowNum) -> rs.getString("holder"));
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public boolean lockFacultyForUpdate(Long facultyId) {
        String sql = "SELECT id FROM faculty WHERE id = :facultyId FOR UPDATE";
        List<Long> ids = namedJdbc.queryForList(sql, new MapSqlParameterSource("facultyId", facultyId), Long.class);
        return !ids.isEmpty();
    }

    @Override
    public Long insert(Allocation allocation) {
        String sql = """
                INSERT INTO allocation (faculty_id, subject_id, academic_year, section, allocated_on)
                VALUES (:facultyId, :subjectId, :academicYear, :section, :allocatedOn)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("facultyId", allocation.getFacultyId())
                .addValue("subjectId", allocation.getSubjectId())
                .addValue("academicYear", allocation.getAcademicYear())
                .addValue("section", allocation.getSection())
                .addValue("allocatedOn", Date.valueOf(allocation.getAllocatedOn()));
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[] { "id" });
        Number key = Objects.requireNonNull(keyHolder.getKey(), "Failed to retrieve generated allocation ID");
        long generatedId = key.longValue();
        allocation.setId(generatedId);
        return generatedId;
    }

    @Override
    public int updateFacultyAssignment(Long allocationId, Long newFacultyId, LocalDate allocatedOn) {
        String sql = """
                UPDATE allocation
                SET faculty_id = :newFacultyId,
                    allocated_on = :allocatedOn
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", allocationId)
                .addValue("newFacultyId", newFacultyId)
                .addValue("allocatedOn", Date.valueOf(allocatedOn));
        return namedJdbc.update(sql, params);
    }

    @Override
    public int deleteById(Long allocationId) {
        String sql = "DELETE FROM allocation WHERE id = :id";
        return namedJdbc.update(sql, new MapSqlParameterSource("id", allocationId));
    }

    private List<FacultyWorkloadSnapshot> queryActiveFacultyWorkloads(Long departmentId, String academicYear) {
        StringBuilder sql = new StringBuilder("""
                SELECT f.id AS faculty_id, f.employee_code, f.full_name, f.designation,
                       f.department_id, d.code AS dept_code, d.name AS dept_name,
                       f.status, f.max_weekly_hours,
                       COUNT(a.id) AS subjects_count,
                       COALESCE(SUM(s.lecture_hours), 0) AS l_hours,
                       COALESCE(SUM(s.tutorial_hours), 0) AS t_hours,
                       COALESCE(SUM(s.practical_hours), 0) AS p_hours
                FROM faculty f
                JOIN department d ON d.id = f.department_id
                LEFT JOIN allocation a
                       ON a.faculty_id = f.id AND a.academic_year = :academicYear
                LEFT JOIN subject s
                       ON s.id = a.subject_id
                WHERE f.status = 'ACTIVE'
                """);
        MapSqlParameterSource params = new MapSqlParameterSource("academicYear", academicYear);
        if (departmentId != null) {
            sql.append(" AND f.department_id = :departmentId ");
            params.addValue("departmentId", departmentId);
        }
        sql.append("""
                 GROUP BY f.id, f.employee_code, f.full_name, f.designation,
                          f.department_id, d.code, d.name, f.status, f.max_weekly_hours
                 ORDER BY d.code ASC, f.full_name ASC
                """);
        return namedJdbc.query(sql.toString(), params, (rs, rowNum) -> mapWorkloadSnapshot(rs, academicYear));
    }

    private String buildFilterClause(AllocationSearchCriteria criteria, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (criteria.getKeyword() != null) {
            where.append("""
                    AND (LOWER(f.full_name) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(f.employee_code) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(s.subject_code) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(s.subject_name) LIKE :kw ESCAPE '\\\\')
                    """);
            params.addValue("kw", SqlHelper.toLikePattern(criteria.getKeyword()));
        }
        if (criteria.getAcademicYear() != null) {
            where.append(" AND a.academic_year = :academicYear ");
            params.addValue("academicYear", criteria.getAcademicYear());
        }
        if (criteria.getDepartmentId() != null) {
            where.append(" AND s.department_id = :departmentId ");
            params.addValue("departmentId", criteria.getDepartmentId());
        }
        if (criteria.getFacultyId() != null) {
            where.append(" AND a.faculty_id = :facultyId ");
            params.addValue("facultyId", criteria.getFacultyId());
        }
        return where.toString();
    }

    private static FacultyWorkloadSnapshot mapWorkloadSnapshot(ResultSet rs, String academicYear) throws SQLException {
        return new FacultyWorkloadSnapshot(
                rs.getLong("faculty_id"),
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getString("designation"),
                rs.getLong("department_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                FacultyStatus.valueOf(rs.getString("status")),
                academicYear,
                rs.getInt("subjects_count"),
                rs.getInt("l_hours"),
                rs.getInt("t_hours"),
                rs.getInt("p_hours"),
                rs.getInt("max_weekly_hours")
        );
    }

    private static Allocation mapAllocation(ResultSet rs, int rowNum) throws SQLException {
        Allocation a = new Allocation();
        a.setId(rs.getLong("id"));
        a.setFacultyId(rs.getLong("faculty_id"));
        a.setSubjectId(rs.getLong("subject_id"));
        a.setAcademicYear(rs.getString("academic_year"));
        a.setSection(rs.getString("section"));
        a.setAllocatedOn(SqlHelper.toLocalDate(rs.getDate("allocated_on")));
        a.setCreatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        return a;
    }
}
