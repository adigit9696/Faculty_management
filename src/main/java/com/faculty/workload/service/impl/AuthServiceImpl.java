package com.faculty.workload.service.impl;

import com.faculty.workload.dao.AdminUserDao;
import com.faculty.workload.model.AdminUser;
import com.faculty.workload.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * BCrypt-verified {@link AuthService} implementation.
 */
@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AdminUserDao adminUserDao;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AdminUserDao adminUserDao, PasswordEncoder passwordEncoder) {
        this.adminUserDao = adminUserDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<AdminUser> authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        String cleanUsername = username.trim();
        Optional<AdminUser> found = adminUserDao.findByUsername(cleanUsername);
        if (found.isEmpty()) {
            log.warn("Failed login attempt for unknown username={}", cleanUsername);
            return Optional.empty();
        }
        AdminUser admin = found.get();
        if (!admin.isActive()) {
            log.warn("Rejected login for inactive admin account={}", admin.getUsername());
            return Optional.empty();
        }
        if (!passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
            log.warn("Invalid password attempt for admin account={}", admin.getUsername());
            return Optional.empty();
        }
        log.info("Authenticated admin session for username={}", admin.getUsername());
        return Optional.of(admin);
    }
}
