package com.faculty.workload.service;

import com.faculty.workload.model.AdminUser;

import java.util.Optional;

/**
 * Service contract handling lightweight session authentication backed by BCrypt hashes.
 */
public interface AuthService {

    /**
     * Verifies admin credentials against stored BCrypt password hashes and active status.
     *
     * @param username    submitted username
     * @param rawPassword submitted plaintext password (never logged)
     * @return authenticated {@link AdminUser}, or empty on invalid/inactive credentials
     */
    Optional<AdminUser> authenticate(String username, String rawPassword);
}
