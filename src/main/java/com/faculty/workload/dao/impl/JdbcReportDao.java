package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.ReportDao;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.UnallocatedSubjectDto;
import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.model.SubjectType;
import com.faculty.workload.util.SqlHelper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Single-round-trip JOIN/GROUP BY JDBC implementation of {@link ReportDao}.
 */
@Repository
public class JdbcReportDao implements ReportDao {

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcReportDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public List<FacultyWorkloadSnapshot> findFacultyWorkloadSnapshots(String academicYear, Long departmentId) {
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
                       ON a.faculty_id = f.id
                      AND (:academicYear IS NULL OR a.academic_year = :academicYear)
                LEFT JOIN subject s
                       ON s.id = a.subject_id
                WHERE (f.status = 'ACTIVE' OR a.id IS NOT NULL)
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("academicYear", academicYear);
        if (departmentId != null) {
            sql.append(" AND f.department_id = :departmentId ");
            params.addValue("departmentId", departmentId);
        }
        sql.append("""
                 GROUP BY f.id, f.employee_code, f.full_name, f.designation,
                          f.department_id, d.code, d.name, f.status, f.max_weekly_hours
                 ORDER BY d.code ASC, f.full_name ASC
                """);

        String effectiveYearLabel = academicYear == null ? "All Years" : academicYear;
        return namedJdbc.query(sql.toString(), params, (rs, rowNum) -> new FacultyWorkloadSnapshot(
                rs.getLong("faculty_id"),
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getString("designation"),
                rs.getLong("department_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                FacultyStatus.valueOf(rs.getString("status")),
                effectiveYearLabel,
                rs.getInt("subjects_count"),
                rs.getInt("l_hours"),
                rs.getInt("t_hours"),
                rs.getInt("p_hours"),
                rs.getInt("max_weekly_hours")
        ));
    }

    @Override
    public Map<Long, List<FacultyAllocatedSubjectDto>> findAllocatedSubjectsGrouped(
            String academicYear, Long departmentId) {
        StringBuilder sql = new StringBuilder("""
                SELECT a.faculty_id, a.id AS allocation_id, s.id AS subject_id,
                       s.subject_code, s.subject_name, a.academic_year, a.section,
                       s.semester, s.type, s.lecture_hours, s.tutorial_hours, s.practical_hours,
                       (s.lecture_hours + s.tutorial_hours + s.practical_hours) AS total_hours,
                       a.allocated_on
                FROM allocation a
                JOIN faculty f ON f.id = a.faculty_id
                JOIN subject s ON s.id = a.subject_id
                WHERE (:academicYear IS NULL OR a.academic_year = :academicYear)
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("academicYear", academicYear);
        if (departmentId != null) {
            sql.append(" AND f.department_id = :departmentId ");
            params.addValue("departmentId", departmentId);
        }
        sql.append(" ORDER BY a.faculty_id ASC, a.academic_year DESC, s.subject_code ASC, a.section ASC ");

        Map<Long, List<FacultyAllocatedSubjectDto>> grouped = new LinkedHashMap<>();
        namedJdbc.query(sql.toString(), params, rs -> {
            long facultyId = rs.getLong("faculty_id");
            FacultyAllocatedSubjectDto item = new FacultyAllocatedSubjectDto(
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
            );
            grouped.computeIfAbsent(facultyId, k -> new ArrayList<>()).add(item);
        });
        return grouped;
    }

    @Override
    public List<DepartmentCatalogMetrics> findDepartmentCatalogMetrics(String academicYear, Long departmentId) {
        StringBuilder sql = new StringBuilder("""
                SELECT d.id AS dept_id, d.code AS dept_code, d.name AS dept_name, d.hod_name,
                       COALESCE(sc.total_subjects, 0) AS total_subjects,
                       COALESCE(ac.alloc_distinct, 0) AS alloc_distinct,
                       COALESCE(ac.alloc_rows, 0) AS alloc_rows
                FROM department d
                LEFT JOIN (
                    SELECT department_id, COUNT(*) AS total_subjects
                    FROM subject
                    GROUP BY department_id
                ) sc ON sc.department_id = d.id
                LEFT JOIN (
                    SELECT s.department_id,
                           COUNT(DISTINCT a.subject_id) AS alloc_distinct,
                           COUNT(*) AS alloc_rows
                    FROM allocation a
                    JOIN subject s ON s.id = a.subject_id
                    WHERE (:academicYear IS NULL OR a.academic_year = :academicYear)
                    GROUP BY s.department_id
                ) ac ON ac.department_id = d.id
                WHERE 1 = 1
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("academicYear", academicYear);
        if (departmentId != null) {
            sql.append(" AND d.id = :departmentId ");
            params.addValue("departmentId", departmentId);
        }
        sql.append(" ORDER BY d.code ASC ");

        return namedJdbc.query(sql.toString(), params, (rs, rowNum) -> new DepartmentCatalogMetrics(
                rs.getLong("dept_id"),
                rs.getString("dept_code"),
                rs.getString("dept_name"),
                rs.getString("hod_name"),
                rs.getInt("total_subjects"),
                rs.getInt("alloc_distinct"),
                rs.getInt("alloc_rows")
        ));
    }

    @Override
    public List<UnallocatedSubjectDto> findUnallocatedSubjects(String academicYear) {
        String sql = """
                SELECT s.id, s.subject_code, s.subject_name, s.department_id,
                       d.code AS dept_code, s.semester,
                       s.lecture_hours, s.tutorial_hours, s.practical_hours
                FROM subject s
                JOIN department d ON d.id = s.department_id
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM allocation a
                    WHERE a.subject_id = s.id
                      AND a.academic_year = :academicYear
                )
                ORDER BY d.code ASC, s.semester ASC, s.subject_code ASC
                """;
        return namedJdbc.query(sql, new MapSqlParameterSource("academicYear", academicYear),
                (rs, rowNum) -> new UnallocatedSubjectDto(
                        rs.getLong("id"),
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getLong("department_id"),
                        rs.getString("dept_code"),
                        rs.getInt("semester"),
                        rs.getInt("lecture_hours"),
                        rs.getInt("tutorial_hours"),
                        rs.getInt("practical_hours")
                ));
    }
}
