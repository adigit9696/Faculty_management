-- ============================================================================
-- Faculty Workload Management System — MySQL 8 Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS faculty_workload
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE faculty_workload;

-- Drop in reverse foreign-key dependency order for clean re-initialization
DROP TABLE IF EXISTS allocation;
DROP TABLE IF EXISTS subject;
DROP TABLE IF EXISTS faculty;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS admin_user;

-- ----------------------------------------------------------------------------
-- 1. Department
-- ----------------------------------------------------------------------------
CREATE TABLE department (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    code       VARCHAR(16)  NOT NULL,
    name       VARCHAR(120) NOT NULL,
    hod_name   VARCHAR(120) NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_department PRIMARY KEY (id),
    CONSTRAINT uk_department_code UNIQUE (code),
    CONSTRAINT uk_department_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Faculty
-- ----------------------------------------------------------------------------
CREATE TABLE faculty (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    employee_code    VARCHAR(20)  NOT NULL,
    full_name        VARCHAR(120) NOT NULL,
    email            VARCHAR(160) NOT NULL,
    phone            VARCHAR(20)  NULL,
    designation      VARCHAR(60)  NOT NULL,
    department_id    BIGINT       NOT NULL,
    qualification    VARCHAR(120) NULL,
    joining_date     DATE         NOT NULL,
    max_weekly_hours INT          NOT NULL DEFAULT 18,
    status           ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_faculty PRIMARY KEY (id),
    CONSTRAINT uk_faculty_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_faculty_email UNIQUE (email),
    CONSTRAINT fk_faculty_department FOREIGN KEY (department_id)
        REFERENCES department (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_faculty_max_hours CHECK (max_weekly_hours BETWEEN 1 AND 40)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_faculty_department ON faculty (department_id);
CREATE INDEX idx_faculty_status     ON faculty (status);
CREATE INDEX idx_faculty_name       ON faculty (full_name);

-- ----------------------------------------------------------------------------
-- 3. Subject / Course
-- ----------------------------------------------------------------------------
CREATE TABLE subject (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    subject_code    VARCHAR(20)  NOT NULL,
    subject_name    VARCHAR(150) NOT NULL,
    department_id   BIGINT       NOT NULL,
    semester        INT          NOT NULL,
    credits         INT          NOT NULL,
    lecture_hours   INT          NOT NULL DEFAULT 0,
    tutorial_hours  INT          NOT NULL DEFAULT 0,
    practical_hours INT          NOT NULL DEFAULT 0,
    type            ENUM('THEORY', 'LAB', 'ELECTIVE', 'PROJECT') NOT NULL DEFAULT 'THEORY',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_subject PRIMARY KEY (id),
    CONSTRAINT uk_subject_code UNIQUE (subject_code),
    CONSTRAINT fk_subject_department FOREIGN KEY (department_id)
        REFERENCES department (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_subject_semester   CHECK (semester BETWEEN 1 AND 8),
    CONSTRAINT chk_subject_credits    CHECK (credits BETWEEN 1 AND 10),
    CONSTRAINT chk_subject_l_hours    CHECK (lecture_hours >= 0),
    CONSTRAINT chk_subject_t_hours    CHECK (tutorial_hours >= 0),
    CONSTRAINT chk_subject_p_hours    CHECK (practical_hours >= 0),
    CONSTRAINT chk_subject_total_hrs  CHECK ((lecture_hours + tutorial_hours + practical_hours) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_subject_dept_sem ON subject (department_id, semester);
CREATE INDEX idx_subject_type     ON subject (type);

-- ----------------------------------------------------------------------------
-- 4. Allocation
-- ----------------------------------------------------------------------------
CREATE TABLE allocation (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    faculty_id    BIGINT      NOT NULL,
    subject_id    BIGINT      NOT NULL,
    academic_year VARCHAR(9)  NOT NULL,
    section       VARCHAR(10) NOT NULL DEFAULT 'A',
    allocated_on  DATE        NOT NULL,
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_allocation PRIMARY KEY (id),
    CONSTRAINT fk_allocation_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculty (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_allocation_subject FOREIGN KEY (subject_id)
        REFERENCES subject (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT uk_allocation_subject_section_year UNIQUE (subject_id, section, academic_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_allocation_faculty_year ON allocation (faculty_id, academic_year);
CREATE INDEX idx_allocation_year         ON allocation (academic_year);

-- ----------------------------------------------------------------------------
-- 5. Admin User (for Phase 7 lightweight session authentication)
-- ----------------------------------------------------------------------------
CREATE TABLE admin_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(60)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    role          VARCHAR(30)  NOT NULL DEFAULT 'ADMIN',
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_admin_user PRIMARY KEY (id),
    CONSTRAINT uk_admin_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
