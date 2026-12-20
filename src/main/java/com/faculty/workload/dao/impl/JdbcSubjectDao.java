package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.SubjectDao;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectListItemDto;
import com.faculty.workload.dto.SubjectSearchCriteria;
import com.faculty.workload.model.Subject;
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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * JDBC implementation of {@link SubjectDao} backed by {@link NamedParameterJdbcTemplate}
 * with parameterized filters, single-query holder summaries, and allowlisted sorting.
 */
@Repository
public class JdbcSubjectDao implements SubjectDao {

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "subjectCode", "s.subject_code",
            "subjectName", "s.subject_name",
            "department", "d.code",
            "semester", "s.semester",
            "credits", "s.credits",
            "type", "s.type",
            "totalHours", "total_hours",
            "allocated", "allocation_count"
    );

    private static final RowMapper<Subject> SUBJECT_ROW_MAPPER = JdbcSubjectDao::mapSubject;
    private static final RowMapper<SubjectListItemDto> LIST_ITEM_ROW_MAPPER = JdbcSubjectDao::mapListItem;

    private static final String SUBJECT_SUMMARY_SELECT = """
            SELECT s.id, s.subject_code, s.subject_name, s.department_id,
                   d.code AS dept_code, d.name AS dept_name,
                   s.semester, s.credits,
                   s.lecture_hours, s.tutorial_hours, s.practical_hours,
                   (s.lecture_hours + s.tutorial_hours + s.practical_hours) AS total_hours,
                   s.type,
                   COALESCE(ac.cnt, 0) AS allocation_count,
                   ac.holders_summary
            FROM subject s
            JOIN department d ON d.id = s.department_id
            LEFT JOIN (
                SELECT a.subject_id,
                       COUNT(*) AS cnt,
                       GROUP_CONCAT(
                           DISTINCT CONCAT(f.full_name, ' (', f.employee_code, ', Sec ', a.section, ', AY ', a.academic_year, ')')
                           ORDER BY a.academic_year DESC, a.section ASC, f.full_name ASC
                           SEPARATOR '; '
                       ) AS holders_summary
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                GROUP BY a.subject_id
            ) ac ON ac.subject_id = s.id
            """;

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcSubjectDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public PagedResult<SubjectListItemDto> findPage(SubjectSearchCriteria criteria) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String whereClause = buildFilterClause(criteria, params);

        String countSql = "SELECT COUNT(*) FROM subject s JOIN department d ON d.id = s.department_id " + whereClause;
        Long totalObj = namedJdbc.queryForObject(countSql, params, Long.class);
        long totalItems = totalObj != null ? totalObj : 0L;

        int pageSize = Math.max(1, criteria.getSize());
        int safePage = PaginationUtil.clampPage(criteria.getPage(), totalItems, pageSize);
        if (totalItems == 0L) {
            return new PagedResult<>(List.of(), safePage, pageSize, 0L);
        }

        String orderExpr = SORT_COLUMN_MAP.getOrDefault(criteria.getSortBy(), "s.subject_code");
        String direction = "desc".equalsIgnoreCase(criteria.getSortDir()) ? "DESC" : "ASC";

        StringBuilder dataSql = new StringBuilder(SUBJECT_SUMMARY_SELECT);
        dataSql.append(whereClause)
               .append(" ORDER BY ").append(orderExpr).append(' ').append(direction).append(", s.id ASC ")
               .append("LIMIT :limit OFFSET :offset");

        params.addValue("limit", pageSize);
        params.addValue("offset", PaginationUtil.calculateOffset(safePage, pageSize));

        List<SubjectListItemDto> rows = namedJdbc.query(dataSql.toString(), params, LIST_ITEM_ROW_MAPPER);
        return new PagedResult<>(rows, safePage, pageSize, totalItems);
    }

    @Override
    public List<SubjectListItemDto> findByDepartmentId(Long departmentId) {
        String sql = SUBJECT_SUMMARY_SELECT
                + " WHERE s.department_id = :departmentId ORDER BY s.semester ASC, s.subject_code ASC ";
        return namedJdbc.query(sql, new MapSqlParameterSource("departmentId", departmentId), LIST_ITEM_ROW_MAPPER);
    }

    @Override
    public Optional<Subject> findById(Long id) {
        String sql = """
                SELECT id, subject_code, subject_name, department_id, semester, credits,
                       lecture_hours, tutorial_hours, practical_hours, type,
                       created_at, updated_at
                FROM subject
                WHERE id = :id
                """;
        List<Subject> rows = namedJdbc.query(sql, new MapSqlParameterSource("id", id), SUBJECT_ROW_MAPPER);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    @Override
    public boolean existsBySubjectCodeExcludingId(String subjectCode, Long excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM subject WHERE LOWER(subject_code) = LOWER(:code)"
                : "SELECT COUNT(*) FROM subject WHERE LOWER(subject_code) = LOWER(:code) AND id <> :excludeId";
        MapSqlParameterSource params = new MapSqlParameterSource("code", subjectCode)
                .addValue("excludeId", excludeId);
        Integer count = namedJdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public List<String> findAllocatedHoldersBySubjectId(Long subjectId) {
        String sql = """
                SELECT CONCAT(f.full_name, ' (', f.employee_code, ', Sec ', a.section, ', AY ', a.academic_year, ')') AS holder
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                WHERE a.subject_id = :subjectId
                ORDER BY a.academic_year DESC, a.section ASC, f.full_name ASC
                """;
        return namedJdbc.query(sql, new MapSqlParameterSource("subjectId", subjectId),
                (rs, rowNum) -> rs.getString("holder"));
    }

    @Override
    public Long insert(Subject subject) {
        String sql = """
                INSERT INTO subject (
                    subject_code, subject_name, department_id, semester, credits,
                    lecture_hours, tutorial_hours, practical_hours, type
                ) VALUES (
                    :subjectCode, :subjectName, :departmentId, :semester, :credits,
                    :lectureHours, :tutorialHours, :practicalHours, :type
                )
                """;
        MapSqlParameterSource params = buildWriteParams(subject);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[] { "id" });
        Number key = Objects.requireNonNull(keyHolder.getKey(), "Failed to retrieve generated subject ID");
        long generatedId = key.longValue();
        subject.setId(generatedId);
        return generatedId;
    }

    @Override
    public int update(Subject subject) {
        String sql = """
                UPDATE subject
                SET subject_code = :subjectCode,
                    subject_name = :subjectName,
                    department_id = :departmentId,
                    semester = :semester,
                    credits = :credits,
                    lecture_hours = :lectureHours,
                    tutorial_hours = :tutorialHours,
                    practical_hours = :practicalHours,
                    type = :type
                WHERE id = :id
                """;
        MapSqlParameterSource params = buildWriteParams(subject).addValue("id", subject.getId());
        return namedJdbc.update(sql, params);
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM subject WHERE id = :id";
        return namedJdbc.update(sql, new MapSqlParameterSource("id", id));
    }

    private String buildFilterClause(SubjectSearchCriteria criteria, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (criteria.getKeyword() != null) {
            where.append("""
                    AND (LOWER(s.subject_code) LIKE :kw ESCAPE '\\\\'
                         OR LOWER(s.subject_name) LIKE :kw ESCAPE '\\\\')
                    """);
            params.addValue("kw", SqlHelper.toLikePattern(criteria.getKeyword()));
        }
        if (criteria.getDepartmentId() != null) {
            where.append(" AND s.department_id = :departmentId ");
            params.addValue("departmentId", criteria.getDepartmentId());
        }
        if (criteria.getSemester() != null) {
            where.append(" AND s.semester = :semester ");
            params.addValue("semester", criteria.getSemester());
        }
        if (criteria.getType() != null) {
            where.append(" AND s.type = :type ");
            params.addValue("type", criteria.getType());
        }
        return where.toString();
    }

    private MapSqlParameterSource buildWriteParams(Subject subject) {
        return new MapSqlParameterSource()
                .addValue("subjectCode", subject.getSubjectCode())
                .addValue("subjectName", subject.getSubjectName())
                .addValue("departmentId", subject.getDepartmentId())
                .addValue("semester", subject.getSemester())
                .addValue("credits", subject.getCredits())
                .addValue("lectureHours", subject.getLectureHours())
                .addValue("tutorialHours", subject.getTutorialHours())
                .addValue("practicalHours", subject.getPracticalHours())
                .addValue("type", subject.getType().name());
    }

    private static Subject mapSubject(ResultSet rs, int rowNum) throws SQLException {
        Subject s = new Subject();
        s.setId(rs.getLong("id"));
        s.setSubjectCode(rs.getString("subject_code"));
        s.setSubjectName(rs.getString("subject_name"));
        s.setDepartmentId(rs.getLong("department_id"));
        s.setSemester(rs.getInt("semester"));
        s.setCredits(rs.getInt("credits"));
        s.setLectureHours(rs.getInt("lecture_hours"));
        s.setTutorialHours(rs.getInt("tutorial_hours"));
        s.setPracticalHours(rs.getInt("practical_hours"));
        s.setType(SubjectType.valueOf(rs.getString("type")));
        s.setCreatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        s.setUpdatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return s;
    }

    private static SubjectListItemDto mapListItem(ResultSet rs, int rowNum) throws SQLException {
        return new SubjectListItemDto(
                rs.getLong("id"),
                rs.getString("subject_code"),
                rs.getString("subject_name"),
                rs.getLong("department_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                rs.getInt("semester"),
                rs.getInt("credits"),
                rs.getInt("lecture_hours"),
                rs.getInt("tutorial_hours"),
                rs.getInt("practical_hours"),
                rs.getInt("total_hours"),
                SubjectType.valueOf(rs.getString("type")),
                rs.getInt("allocation_count"),
                rs.getString("holders_summary")
        );
    }
}
