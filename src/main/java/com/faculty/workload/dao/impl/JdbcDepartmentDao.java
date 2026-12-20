package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.DepartmentDao;
import com.faculty.workload.dto.DepartmentSummaryDto;
import com.faculty.workload.model.Department;
import com.faculty.workload.util.SqlHelper;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * JDBC implementation of {@link DepartmentDao} backed by {@link NamedParameterJdbcTemplate}.
 */
@Repository
public class JdbcDepartmentDao implements DepartmentDao {

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "code", "d.code",
            "name", "d.name",
            "hodName", "COALESCE(d.hod_name, '')",
            "facultyCount", "faculty_count",
            "subjectCount", "subject_count"
    );

    private static final RowMapper<Department> DEPARTMENT_ROW_MAPPER = JdbcDepartmentDao::mapDepartment;
    private static final RowMapper<DepartmentSummaryDto> SUMMARY_ROW_MAPPER = JdbcDepartmentDao::mapSummary;

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcDepartmentDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public List<DepartmentSummaryDto> findAllSummaries(String keyword, String sortBy, String sortDir) {
        String orderExpr = SORT_COLUMN_MAP.getOrDefault(sortBy == null ? "code" : sortBy, "d.code");
        String direction = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        StringBuilder sql = new StringBuilder("""
                SELECT d.id, d.code, d.name, d.hod_name, d.created_at, d.updated_at,
                       COALESCE(fc.cnt, 0) AS faculty_count,
                       COALESCE(sc.cnt, 0) AS subject_count
                FROM department d
                LEFT JOIN (SELECT department_id, COUNT(*) AS cnt FROM faculty GROUP BY department_id) fc
                       ON fc.department_id = d.id
                LEFT JOIN (SELECT department_id, COUNT(*) AS cnt FROM subject GROUP BY department_id) sc
                       ON sc.department_id = d.id
                WHERE 1 = 1
                """);

        MapSqlParameterSource params = new MapSqlParameterSource();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                     AND (LOWER(d.code) LIKE :kw ESCAPE '\\\\'
                          OR LOWER(d.name) LIKE :kw ESCAPE '\\\\'
                          OR LOWER(COALESCE(d.hod_name, '')) LIKE :kw ESCAPE '\\\\')
                    """);
            params.addValue("kw", SqlHelper.toLikePattern(keyword));
        }
        sql.append(" ORDER BY ").append(orderExpr).append(' ').append(direction).append(", d.id ASC");

        return namedJdbc.query(sql.toString(), params, SUMMARY_ROW_MAPPER);
    }

    @Override
    public List<Department> findAllOrderByCode() {
        String sql = """
                SELECT id, code, name, hod_name, created_at, updated_at
                FROM department
                ORDER BY code ASC
                """;
        return namedJdbc.query(sql, DEPARTMENT_ROW_MAPPER);
    }

    @Override
    public Optional<Department> findById(Long id) {
        String sql = """
                SELECT id, code, name, hod_name, created_at, updated_at
                FROM department
                WHERE id = :id
                """;
        List<Department> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), DEPARTMENT_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public Optional<DepartmentSummaryDto> findSummaryById(Long id) {
        String sql = """
                SELECT d.id, d.code, d.name, d.hod_name, d.created_at, d.updated_at,
                       (SELECT COUNT(*) FROM faculty f WHERE f.department_id = d.id) AS faculty_count,
                       (SELECT COUNT(*) FROM subject s WHERE s.department_id = d.id) AS subject_count
                FROM department d
                WHERE d.id = :id
                """;
        List<DepartmentSummaryDto> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), SUMMARY_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public boolean existsByCodeExcludingId(String code, Long excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM department WHERE LOWER(code) = LOWER(:code)"
                : "SELECT COUNT(*) FROM department WHERE LOWER(code) = LOWER(:code) AND id <> :excludeId";
        MapSqlParameterSource params = new MapSqlParameterSource("code", code)
                .addValue("excludeId", excludeId);
        Integer count = namedJdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByNameExcludingId(String name, Long excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM department WHERE LOWER(name) = LOWER(:name)"
                : "SELECT COUNT(*) FROM department WHERE LOWER(name) = LOWER(:name) AND id <> :excludeId";
        MapSqlParameterSource params = new MapSqlParameterSource("name", name)
                .addValue("excludeId", excludeId);
        Integer count = namedJdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public long countAllFaculty() {
        Long count = namedJdbc.getJdbcOperations().queryForObject("SELECT COUNT(*) FROM faculty", Long.class);
        return count != null ? count : 0L;
    }

    @Override
    public long countAllSubjects() {
        Long count = namedJdbc.getJdbcOperations().queryForObject("SELECT COUNT(*) FROM subject", Long.class);
        return count != null ? count : 0L;
    }

    @Override
    public Long insert(Department department) {
        String sql = """
                INSERT INTO department (code, name, hod_name)
                VALUES (:code, :name, :hodName)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("code", department.getCode())
                .addValue("name", department.getName())
                .addValue("hodName", department.getHodName());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[] { "id" });
        Number key = Objects.requireNonNull(keyHolder.getKey(), "Failed to retrieve generated department ID");
        long generatedId = key.longValue();
        department.setId(generatedId);
        return generatedId;
    }

    @Override
    public int update(Department department) {
        String sql = """
                UPDATE department
                SET code = :code,
                    name = :name,
                    hod_name = :hodName
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", department.getId())
                .addValue("code", department.getCode())
                .addValue("name", department.getName())
                .addValue("hodName", department.getHodName());
        return namedJdbc.update(sql, params);
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM department WHERE id = :id";
        return namedJdbc.update(sql, new MapSqlParameterSource("id", id));
    }

    private static Department mapDepartment(ResultSet rs, int rowNum) throws SQLException {
        Department dept = new Department();
        dept.setId(rs.getLong("id"));
        dept.setCode(rs.getString("code"));
        dept.setName(rs.getString("name"));
        dept.setHodName(rs.getString("hod_name"));
        dept.setCreatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        dept.setUpdatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return dept;
    }

    private static DepartmentSummaryDto mapSummary(ResultSet rs, int rowNum) throws SQLException {
        return new DepartmentSummaryDto(
                rs.getLong("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("hod_name"),
                rs.getInt("faculty_count"),
                rs.getInt("subject_count"),
                SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")),
                SqlHelper.toLocalDateTime(rs.getTimestamp("updated_at"))
        );
    }
}
