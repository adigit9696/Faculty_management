package com.faculty.workload.dao;

import com.faculty.workload.model.AdminUser;

import java.util.Optional;

/**
 * Persistence contract for admin accounts ({@code admin_user} table).
 */
public interface AdminUserDao {

    /**
     * Looks up an admin account by username (case-insensitive).
     *
     * @param username login identifier
     * @return admin user if present
     */
    Optional<AdminUser> findByUsername(String username);
}
