-- ============================================================================
-- Faculty Workload Management System — Realistic Seed Data
-- 4 Departments | 12 Faculty | 25 Subjects | 20 Allocations | 1 Admin User
-- ============================================================================

USE faculty_workload;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE allocation;
TRUNCATE TABLE subject;
TRUNCATE TABLE faculty;
TRUNCATE TABLE department;
TRUNCATE TABLE admin_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Departments (4)
-- ----------------------------------------------------------------------------
INSERT INTO department (id, code, name, hod_name) VALUES
    (1, 'CSE',  'Computer Science & Engineering',         'Dr. Arvind Kulkarni'),
    (2, 'ECE',  'Electronics & Communication Engineering', 'Dr. Meenakshi Iyer'),
    (3, 'ME',   'Mechanical Engineering',                 'Dr. Rajeshwar Nair'),
    (4, 'MATH', 'Mathematics & Computing',                'Dr. Sunita Deshmukh');

-- ----------------------------------------------------------------------------
-- 2. Faculty (12)
-- ----------------------------------------------------------------------------
INSERT INTO faculty (
    id, employee_code, full_name, email, phone, designation,
    department_id, qualification, joining_date, max_weekly_hours, status
) VALUES
    (1,  'FAC-CSE-001', 'Dr. Arvind Kulkarni',  'arvind.kulkarni@fwms.edu',  '+91-9810011001', 'Professor',           1, 'Ph.D. (Distributed Systems)',      '2014-07-15', 14, 'ACTIVE'),
    (2,  'FAC-CSE-002', 'Prof. Neha Sharma',    'neha.sharma@fwms.edu',      '+91-9810011002', 'Associate Professor', 1, 'M.Tech, Ph.D. (Data Engineering)', '2017-08-01', 16, 'ACTIVE'),
    (3,  'FAC-CSE-003', 'Rohan Verma',          'rohan.verma@fwms.edu',      '+91-9810011003', 'Assistant Professor', 1, 'M.Tech (Software Systems)',        '2020-01-10', 18, 'ACTIVE'),
    (4,  'FAC-CSE-004', 'Ananya Sen',           'ananya.sen@fwms.edu',       '+91-9810011004', 'Assistant Professor', 1, 'M.Tech (AI & ML)',                 '2021-07-20', 18, 'ACTIVE'),

    (5,  'FAC-ECE-001', 'Dr. Meenakshi Iyer',   'meenakshi.iyer@fwms.edu',   '+91-9810022001', 'Professor',           2, 'Ph.D. (VLSI Design)',              '2013-06-12', 14, 'ACTIVE'),
    (6,  'FAC-ECE-002', 'Prof. Vikram Menon',   'vikram.menon@fwms.edu',     '+91-9810022002', 'Associate Professor', 2, 'M.Tech, Ph.D. (Embedded Systems)', '2018-07-09', 16, 'ACTIVE'),
    (7,  'FAC-ECE-003', 'Kavita Joshi',         'kavita.joshi@fwms.edu',     '+91-9810022003', 'Assistant Professor', 2, 'M.Tech (Signal Processing)',       '2021-08-16', 18, 'ACTIVE'),

    (8,  'FAC-ME-001',  'Dr. Rajeshwar Nair',   'rajeshwar.nair@fwms.edu',   '+91-9810033001', 'Professor',           3, 'Ph.D. (Thermal Engineering)',      '2012-07-02', 14, 'ACTIVE'),
    (9,  'FAC-ME-002',  'Prof. Siddharth Rao',  'siddharth.rao@fwms.edu',    '+91-9810033002', 'Associate Professor', 3, 'M.Tech (CAD/CAM)',                 '2019-01-14', 16, 'ACTIVE'),
    (10, 'FAC-ME-003',  'Deepak Malhotra',      'deepak.malhotra@fwms.edu',  '+91-9810033003', 'Lecturer',            3, 'M.E. (Manufacturing)',             '2022-07-25', 20, 'ACTIVE'),

    (11, 'FAC-MAT-001', 'Dr. Sunita Deshmukh',  'sunita.deshmukh@fwms.edu',  '+91-9810044001', 'Professor',           4, 'Ph.D. (Applied Mathematics)',      '2015-07-01', 14, 'ACTIVE'),
    (12, 'FAC-MAT-002', 'Dr. Pranav Chatterjee','pranav.chatterjee@fwms.edu','+91-9810044002', 'Associate Professor', 4, 'Ph.D. (Operations Research)',      '2018-09-03', 16, 'INACTIVE');

-- ----------------------------------------------------------------------------
-- 3. Subjects / Courses (25)
-- ----------------------------------------------------------------------------
INSERT INTO subject (
    id, subject_code, subject_name, department_id, semester, credits,
    lecture_hours, tutorial_hours, practical_hours, type
) VALUES
    -- CSE (9 subjects)
    (1,  'CS301', 'Data Structures & Algorithms',          1, 3, 4, 3, 1, 0, 'THEORY'),
    (2,  'CS302', 'Data Structures Lab',                   1, 3, 2, 0, 0, 4, 'LAB'),
    (3,  'CS401', 'Database Management Systems',           1, 4, 4, 3, 1, 0, 'THEORY'),
    (4,  'CS402', 'Database Systems Lab',                  1, 4, 2, 0, 0, 4, 'LAB'),
    (5,  'CS501', 'Operating Systems',                     1, 5, 4, 3, 1, 0, 'THEORY'),
    (6,  'CS502', 'Computer Networks',                     1, 5, 4, 3, 0, 2, 'THEORY'),
    (7,  'CS601', 'Software Engineering & Architecture',   1, 6, 4, 3, 1, 0, 'THEORY'),
    (8,  'CS701', 'Machine Learning Foundations',          1, 7, 3, 3, 0, 0, 'ELECTIVE'),
    (9,  'CS801', 'Capstone Major Project',                1, 8, 6, 0, 2, 4, 'PROJECT'),

    -- ECE (6 subjects)
    (10, 'EC301', 'Digital Logic & Circuit Design',        2, 3, 4, 3, 1, 0, 'THEORY'),
    (11, 'EC302', 'Digital Electronics Lab',               2, 3, 2, 0, 0, 4, 'LAB'),
    (12, 'EC401', 'Microprocessors & Microcontrollers',    2, 4, 4, 3, 0, 2, 'THEORY'),
    (13, 'EC501', 'Signals & Systems',                     2, 5, 4, 3, 1, 0, 'THEORY'),
    (14, 'EC601', 'VLSI System Design',                    2, 6, 3, 3, 0, 0, 'ELECTIVE'),
    (15, 'EC701', 'Embedded IoT Workshop',                 2, 7, 3, 1, 0, 4, 'PROJECT'),

    -- ME (6 subjects)
    (16, 'ME301', 'Engineering Thermodynamics',            3, 3, 4, 3, 1, 0, 'THEORY'),
    (17, 'ME302', 'Fluid Mechanics & Hydraulics',          3, 3, 4, 3, 1, 0, 'THEORY'),
    (18, 'ME401', 'Manufacturing Processes Lab',           3, 4, 2, 0, 0, 4, 'LAB'),
    (19, 'ME501', 'Machine Design I',                      3, 5, 4, 3, 1, 0, 'THEORY'),
    (20, 'ME601', 'Finite Element Analysis',               3, 6, 3, 2, 1, 0, 'ELECTIVE'),
    (21, 'ME701', 'Robotics & Automation Project',         3, 7, 4, 0, 1, 4, 'PROJECT'),

    -- MATH (4 subjects)
    (22, 'MA101', 'Linear Algebra & Calculus',             4, 1, 4, 3, 1, 0, 'THEORY'),
    (23, 'MA201', 'Discrete Mathematics',                  4, 2, 4, 3, 1, 0, 'THEORY'),
    (24, 'MA301', 'Probability & Statistics',              4, 3, 4, 3, 1, 0, 'THEORY'),
    (25, 'MA501', 'Numerical & Statistical Computing Lab', 4, 5, 2, 0, 0, 4, 'LAB');

-- ----------------------------------------------------------------------------
-- 4. Allocations (20) for Academic Year 2025-2026
--    Designed to exercise Under-loaded (<70%), Optimal (70-100%), Overloaded (>100%)
-- ----------------------------------------------------------------------------
INSERT INTO allocation (faculty_id, subject_id, academic_year, section, allocated_on) VALUES
    -- FAC-CSE-001 (max 14): 4 + 4 + 3 = 11 hrs (78.6% - OPTIMAL)
    (1, 5,  '2025-2026', 'A', '2025-07-10'),
    (1, 7,  '2025-2026', 'A', '2025-07-10'),
    (1, 8,  '2025-2026', 'A', '2025-07-11'),

    -- FAC-CSE-002 (max 16): 4 + 4 + 5 = 13 hrs (81.3% - OPTIMAL)
    (2, 3,  '2025-2026', 'A', '2025-07-10'),
    (2, 4,  '2025-2026', 'A', '2025-07-10'),
    (2, 6,  '2025-2026', 'A', '2025-07-12'),

    -- FAC-CSE-003 (max 18): 4 + 4 + 4 + 4 + 4 = 20 hrs (111.1% - OVERLOADED demo record)
    (3, 1,  '2025-2026', 'A', '2025-07-10'),
    (3, 1,  '2025-2026', 'B', '2025-07-10'),
    (3, 2,  '2025-2026', 'A', '2025-07-11'),
    (3, 2,  '2025-2026', 'B', '2025-07-11'),
    (3, 3,  '2025-2026', 'B', '2025-07-12'),

    -- FAC-CSE-004 (max 18): 6 hrs (33.3% - UNDER_LOADED)
    (4, 9,  '2025-2026', 'A', '2025-07-14'),

    -- FAC-ECE-001 (max 14): 4 + 3 = 7 hrs (50.0% - UNDER_LOADED)
    (5, 13, '2025-2026', 'A', '2025-07-10'),
    (5, 14, '2025-2026', 'A', '2025-07-11'),

    -- FAC-ECE-002 (max 16): 5 + 5 = 10 hrs (62.5% - UNDER_LOADED)
    (6, 12, '2025-2026', 'A', '2025-07-10'),
    (6, 15, '2025-2026', 'A', '2025-07-13'),

    -- FAC-ECE-003 (max 18): 4 + 4 = 8 hrs (44.4% - UNDER_LOADED)
    (7, 10, '2025-2026', 'A', '2025-07-10'),
    (7, 11, '2025-2026', 'A', '2025-07-10'),

    -- FAC-ME-001 (max 14): 4 hrs (28.6% - UNDER_LOADED)
    (8, 16, '2025-2026', 'A', '2025-07-10'),

    -- FAC-MAT-001 (max 14): 4 hrs (28.6% - UNDER_LOADED)
    (11, 22, '2025-2026', 'A', '2025-07-10');

-- Note: Subjects left unallocated in 2025-2026 for Dashboard & Allocation demos:
-- EC/ME/MATH unallocated: ME302, ME401, ME501, ME601, ME701, MA201, MA301, MA501 (plus extra sections)

-- ----------------------------------------------------------------------------
-- 5. Admin User (Phase 7 BCrypt Auth — username: admin / password: Admin@2026)
-- ----------------------------------------------------------------------------
INSERT INTO admin_user (username, password_hash, full_name, role, active) VALUES
    ('admin', '$2a$10$akUuwAjam0KxcS22C4pU/OafhyW31WV5TlTuxMDOPdMY0XyAtoH3u', 'Academic Dean Administrator', 'ADMIN', TRUE);
