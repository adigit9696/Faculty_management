package com.faculty.workload.dao.impl;

import com.faculty.workload.dao.AdminUserDao;
import com.faculty.workload.model.AdminUser;
import com.faculty.workload.util.SqlHelper;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link AdminUserDao} backed by {@link NamedParameterJdbcTemplate}.
 */
@Repository
public class JdbcAdminUserDao implements AdminUserDao {

    private static final RowMapper<AdminUser> ROW_MAPPER = JdbcAdminUserDao::mapRow;

    private final NamedParameterJdbcTemplate namedJdbc;

    public JdbcAdminUserDao(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    @Override
    public Optional<AdminUser> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        String sql = """
                SELECT id, username, password_hash, full_name, role, active, created_at
                FROM admin_user
                WHERE LOWER(username) = LOWER(:username)
                """;
        List<AdminUser> rows = namedJdbc.query(
                sql,
                new MapSqlParameterSource("username", username.trim()),
                ROW_MAPPER
        );
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }

    private static AdminUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        AdminUser user = new AdminUser();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("active"));
        user.setCreatedAt(SqlHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        return user;
    }
}
