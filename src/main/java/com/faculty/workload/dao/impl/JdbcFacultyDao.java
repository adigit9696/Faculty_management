package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.FacultyDao;
import com.faculty.workload.dto.FacultyDetailDto;
import com.faculty.workload.dto.FacultyListItemDto;
import com.faculty.workload.dto.FacultySearchCriteria;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.model.Faculty;
import com.faculty.workload.model.FacultyStatus;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * JDBC implementation of {@link FacultyDao} backed by {@link NamedParameterJdbcTemplate}
 * with parameterized filters and allowlisted sorting.
 */
@Repository
public class JdbcFacultyDao implements FacultyDao {

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "employeeCode", "f.employee_code",
            "fullName", "f.full_name",
            "department", "d.code",
            "designation", "f.designation",
            "qualification", "COALESCE(f.qualification, '')",
            "maxWeeklyHours", "f.max_weekly_hours",
            "status", "f.status",
            "assignedHours", "assigned_hours"
    );

    private static final RowMapper<Faculty> FACULTY_ROW_MAPPER = JdbcFacultyDao::mapFaculty;
    private static final RowMapper<FacultyListItemDto> LIST_ITEM_ROW_MAPPER = JdbcFacultyDao::mapListItem;
    private static final RowMapper<FacultyDetailDto> DETAIL_ROW_MAPPER = JdbcFacultyDao::mapDetail;

    private static final String FACULTY_WORKLOAD_SELECT = """
            SELECT f.id, f.employee_code, f.full_name, f.email, f.phone,
                   f.designation, f.department_id, d.code AS dept_code, d.name AS dept_name,
                   f.qualification, f.joining_date, f.max_weekly_hours, f.status,
                   COALESCE(ac.cnt, 0) AS allocation_count,
                   COALESCE(yh.assigned_hours, 0) AS assigned_hours
            FROM faculty f
            JOIN department d ON d.id = f.department_id
            LEFT JOIN (SELECT faculty_id, COUNT(*) AS cnt FROM allocation GROUP BY faculty_id) ac
                   ON ac.faculty_id = f.id
            LEFT JOIN (
                SELECT a2.faculty_id,
                       COALESCE(SUM(s2.lecture_hours + s2.tutorial_hours + s2.practical_hours), 0) AS assigned_hours
                FROM allocation a2
                JOIN subject s2 ON s2.id = a2.subject_id
                WHERE a2.academic_year = :academicYear
                GROUP BY a2.faculty_id
            ) yh ON yh.faculty_id = f.id
            """;

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcFacultyDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public PagedResult<FacultyListItemDto> findPage(FacultySearchCriteria criteria, String academicYear) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("academicYear", academicYear);
        String whereClause = buildFilterClause(criteria, params);

        String countSql = "SELECT COUNT(*) FROM faculty f JOIN department d ON d.id = f.department_id " + whereClause;
        Long totalObj = namedJdbc.queryForObject(countSql, params, Long.class);
        long totalItems = totalObj != null ? totalObj : 0L;

        int pageSize = Math.max(1, criteria.getSize());
        int safePage = PaginationUtil.clampPage(criteria.getPage(), totalItems, pageSize);
        if (totalItems == 0L) {
            return new PagedResult<>(List.of(), safePage, pageSize, 0L);
        }

        String orderExpr = SORT_COLUMN_MAP.getOrDefault(criteria.getSortBy(), "f.full_name");
        String direction = "desc".equalsIgnoreCase(criteria.getSortDir()) ? "DESC" : "ASC";

        StringBuilder dataSql = new StringBuilder(FACULTY_WORKLOAD_SELECT);
        dataSql.append(whereClause)
               .append(" ORDER BY ").append(orderExpr).append(' ').append(direction).append(", f.id ASC ")
               .append("LIMIT :limit OFFSET :offset");

        params.addValue("limit", pageSize);
        params.addValue("offset", PaginationUtil.calculateOffset(safePage, pageSize));

        List<FacultyListItemDto> rows = namedJdbc.query(dataSql.toString(), params, LIST_ITEM_ROW_MAPPER);
        return new PagedResult<>(rows, safePage, pageSize, totalItems);
    }

    @Override
    public List<FacultyListItemDto> findByDepartmentId(Long departmentId, String academicYear) {
        String sql = FACULTY_WORKLOAD_SELECT
                + " WHERE f.department_id = :departmentId ORDER BY f.status ASC, f.full_name ASC ";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("departmentId", departmentId)
                .addValue("academicYear", academicYear);
        return namedJdbc.query(sql, params, LIST_ITEM_ROW_MAPPER);
    }

    @Override
    public List<FacultyListItemDto> findOutsideDepartment(Long departmentId, String academicYear) {
        String sql = FACULTY_WORKLOAD_SELECT
                + " WHERE f.department_id <> :departmentId ORDER BY d.code ASC, f.full_name ASC ";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("departmentId", departmentId)
                .addValue("academicYear", academicYear);
        return namedJdbc.query(sql, params, LIST_ITEM_ROW_MAPPER);
    }

    @Override
    public Optional<Faculty> findById(Long id) {
        String sql = """
                SELECT id, employee_code, full_name, email, phone, designation,
                       department_id, qualification, joining_date, max_weekly_hours,
                       status, created_at, updated_at
                FROM faculty
                WHERE id = :id
                """;
        List<Faculty> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), FACULTY_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public Optional<FacultyDetailDto> findDetailById(Long id) {
        String sql = """
                SELECT f.id, f.employee_code, f.full_name, f.email, f.phone,
                       f.designation, f.department_id, d.code AS dept_code, d.name AS dept_name,
                       f.qualification, f.joining_date, f.max_weekly_hours, f.status,
                       f.created_at, f.updated_at,
                       (SELECT COUNT(*) FROM allocation a WHERE a.faculty_id = f.id) AS allocation_count
                FROM faculty f
                JOIN department d ON d.id = f.department_id
                WHERE f.id = :id
                """;
        List<FacultyDetailDto> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), DETAIL_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public boolean existsByEmployeeCodeExcludingId(String employeeCode, Long excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM faculty WHERE LOWER(employee_code) = LOWER(:code)"
                : "SELECT COUNT(*) FROM faculty WHERE LOWER(employee_code) = LOWER(:code) AND id <> :excludeId";
        MapSqlParameterSource params = new MapSqlParameterSource("code", employeeCode)
                .addValue("excludeId", excludeId);
        Integer count = namedJdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmailExcludingId(String email, Long excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM faculty WHERE LOWER(email) = LOWER(:email)"
                : "SELECT COUNT(*) FROM faculty WHERE LOWER(email) = LOWER(:email) AND id <> :excludeId";
        MapSqlParameterSource params = new MapSqlParameterSource("email", email)
                .addValue("excludeId", excludeId);
        Integer count = namedJdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public int countAllocationsByFacultyId(Long facultyId) {
        String sql = "SELECT COUNT(*) FROM allocation WHERE faculty_id = :facultyId";
        Integer count = namedJdbc.queryForObject(sql, new MapSqlParameterSource("facultyId", facultyId), Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public Long insert(Faculty faculty) {
        String sql = """
                INSERT INTO faculty (
                    employee_code, full_name, email, phone, designation,
                    department_id, qualification, joining_date, max_weekly_hours, status
                ) VALUES (
                    :employeeCode, :fullName, :email, :phone, :designation,
                    :departmentId, :qualification, :joiningDate, :maxWeeklyHours, :status
                )
                """;
        MapSqlParameterSource params = buildWriteParams(faculty);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[] { "id" });
        Number key = Objects.requireNonNull(keyHolder.getKey(), "Failed to retrieve generated faculty ID");
        long generatedId = key.longValue();
        faculty.setId(generatedId);
        return generatedId;
    }

    @Override
    public int update(Faculty faculty) {
        String sql = """
                UPDATE faculty
                SET employee_code = :employeeCode,
                    full_name = :fullName,
                    email = :email,
                    phone = :phone,
                    designation = :designation,
                    department_id = :departmentId,
                    qualification = :qualification,
                    joining_date = :joiningDate,
                    max_weekly_hours = :maxWeeklyHours,
                    status = :status
                WHERE id = :id
                """;
        MapSqlParameterSource params = buildWriteParams(faculty).addValue("id", faculty.getId());
        return namedJdbc.update(sql, params);
    }

    @Override
    public int updateStatus(Long id, FacultyStatus status) {
        String sql = "UPDATE faculty SET status = :status WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("status", status.name());
        return namedJdbc.update(sql, params);
    }

    @Override
    public int updateDepartment(Long id, Long departmentId) {
        String sql = "UPDATE faculty SET department_id = :departmentId WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("departmentId", departmentId);
        return namedJdbc.update(sql, params);
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM faculty WHERE id = :id";
        return namedJdbc.update(sql, new MapSqlParameterSource("id", id));
    }

    private String buildFilterClause(FacultySearchCriteria criteria, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (criteria.getKeyword() != null) {
            where.append("""
                    AND (LOWER(f.employee_code) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(f.full_name) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(f.email) LIKE :kw ESCAPE '\\\\')
                    """);
            params.addValue("kw", SqlHelper.toLikePattern(criteria.getKeyword()));
        }
        if (criteria.getDepartmentId() != null) {
            where.append(" AND f.department_id = :departmentId ");
            params.addValue("departmentId", criteria.getDepartmentId());
        }
        if (criteria.getDesignation() != null) {
            where.append(" AND f.designation = :designation ");
            params.addValue("designation", criteria.getDesignation());
        }
        if (criteria.getStatus() != null) {
            where.append(" AND f.status = :status ");
            params.addValue("status", criteria.getStatus());
        }
        return where.toString();
    }

    private MapSqlParameterSource buildWriteParams(Faculty faculty) {
        return new MapSqlParameterSource()
                .addValue("employeeCode", faculty.getEmployeeCode())
                .addValue("fullName", faculty.getFullName())
                .addValue("email", faculty.getEmail())
                .addValue("phone", faculty.getPhone())
                .addValue("designation", faculty.getDesignation())
                .addValue("departmentId", faculty.getDepartmentId())
                .addValue("qualification", faculty.getQualification())
                .addValue("joiningDate", Date.valueOf(faculty.getJoiningDate()))
                .addValue("maxWeeklyHours", faculty.getMaxWeeklyHours())
                .addValue("status", faculty.getStatus().name());
    }

    private static Faculty mapFaculty(ResultSet rs, int rowNum) throws SQLException {
        Faculty f = new Faculty();
        f.setId(rs.getLong("id"));
        f.setEmployeeCode(rs.getString("employee_code"));
        f.setFullName(rs.getString("full_name"));
        f.setEmail(rs.getString("email"));
        f.setPhone(rs.getString("phone"));
        f.setDesignation(rs.getString("designation"));
        f.setDepartmentId(rs.getLong("department_id"));
        f.setQualification(rs.getString("qualification"));
        f.setJoiningDate(SqlHelper.toLocalDate(rs.getDate("joining_date")));
        f.setMaxWeeklyHours(rs.getInt("max_weekly_hours"));
        f.setStatus(FacultyStatus.valueOf(rs.getString("status")));
        f.setCreatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        f.setUpdatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return f;
    }

    private static FacultyListItemDto mapListItem(ResultSet rs, int rowNum) throws SQLException {
        return new FacultyListItemDto(
                rs.getLong("id"),
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("designation"),
                rs.getLong("department_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                rs.getString("qualification"),
                SqlHelper.toLocalDate(rs.getDate("joining_date")),
                rs.getInt("max_weekly_hours"),
                FacultyStatus.valueOf(rs.getString("status")),
                rs.getInt("allocation_count"),
                rs.getInt("assigned_hours")
        );
    }

    private static FacultyDetailDto mapDetail(ResultSet rs, int rowNum) throws SQLException {
        return new FacultyDetailDto(
                rs.getLong("id"),
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("designation"),
                rs.getLong("department_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                rs.getString("qualification"),
                SqlHelper.toLocalDate(rs.getDate("joining_date")),
                rs.getInt("max_weekly_hours"),
                FacultyStatus.valueOf(rs.getString("status")),
                rs.getInt("allocation_count"),
                SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")),
                SqlHelper.toLocalDateTime(rs.getTimestamp("updated_at"))
        );
    }
}
