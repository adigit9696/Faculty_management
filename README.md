# Faculty Workload Management System (FWMS)

A production-grade academic administration web application built on **Java 17**, **Spring Framework 6 (Spring MVC + Spring JDBC — No Spring Boot)**, **HikariCP**, **MySQL 8**, **JSP + JSTL + Bootstrap 5 (local)**, **Chart.js 4.4 (local)**, and **Apache Tomcat 10.1**.

Designed with the `ui-ux-pro-max` system and **Stitch** screen references, featuring a dual **Light Mode ("Swiss Academic Precision", default)** and **Dark Mode ("Midnight Academic Console")** toggle.

---

## 1. Key Features Implemented

* **Lightweight Session Auth & Security (`AuthController` / `AuthInterceptor`):**
  * Institutional admin login backed by `BCryptPasswordEncoder` (`admin_user` table), safe session regeneration against session fixation, redirect-after-login tracking, and show/hide password toggle.
* **Module 1 — Department & Faculty Management (`DepartmentController`, `FacultyController`):**
  * Split-panel Department directory with quick add/edit, search, sortable columns, KPI summary strip, and referential-integrity delete blocking.
  * Paginated Faculty directory (table on desktop + responsive cards on mobile) with keyword search, department/designation/status filters, multi-column sorting, Bean Validation + accessible error summary banner, `ACTIVE`/`INACTIVE` modal toggle, and allocation-guarded delete protection.
* **Module 2 — Course & Subject Catalog (`SubjectController`):**
  * Multi-filter Subject catalog (department, semester, type), L-T-P & weekly hours badges, `Allocated`/`Unallocated` status badges with holder previews.
  * Split Add/Edit form with sticky **Live Weekly Hours Summary** panel computing real-time L+T+P total, stacked bar distribution, and credit-to-hour ratio; delete protection names every faculty member holding the course.
* **Module 3 — Guided Subject Allocation & Single-Source Workload Engine (`AllocationController`, `WorkloadService`):**
  * 4-step Guided Allocation flow (`Academic Year -> Department -> Active Faculty -> Subject & Section`) paired with a sticky **Live Workload Impact Panel**.
  * Transactional service rules using `SELECT ... FOR UPDATE` row locking: blocks inactive faculty, prevents duplicate `(subject, section, academic_year)` assignments, and blocks over-max hours (`workload.blockOverAllocation=true`) with detailed excess metrics.
  * Full Allocations list with filters, sorting, pagination, capacity-checked **Reassign Modal**, and confirmation remove modal; live Workload Meter & allocated subjects table on Faculty Profile (`/faculty/{id}`).
* **Modules 4 & 5 — Reports, CSV Exports, Print Styles & Dashboard (`ReportController`, `DashboardController`):**
  * **Academic Workload Overview Dashboard (`/dashboard`):** 4 KPI cards, reactive Light/Dark **Chart.js** grouped bar chart (`Under-loaded <70%`, `Optimal 70–100%`, `Overloaded >100%`) with accessible numeric table fallback, Unallocated Subjects quick-assign panel, and Top 5 Most Loaded Faculty.
  * **Faculty-Wise & Department-Wise Reports (`/reports/faculty`, `/reports/departments`):** Single-round-trip `JOIN`/`GROUP BY` queries (zero N+1), expandable course drill-downs, aggregate totals rows, **RFC 4180 CSV exports** (formula-injection safe), and **Light-mode Print Stylesheet**.

---

## 2. Database Entity-Relationship Diagram

```mermaid
erDiagram
    DEPARTMENT ||--o{ FACULTY : employs
    DEPARTMENT ||--o{ SUBJECT : offers
    FACULTY ||--o{ ALLOCATION : teaches
    SUBJECT ||--o{ ALLOCATION : assigned_in

    DEPARTMENT {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR name UK
        VARCHAR hod_name
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    FACULTY {
        BIGINT id PK
        VARCHAR employee_code UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR designation
        BIGINT department_id FK
        VARCHAR qualification
        DATE joining_date
        INT max_weekly_hours
        ENUM status
    }

    SUBJECT {
        BIGINT id PK
        VARCHAR subject_code UK
        VARCHAR subject_name
        BIGINT department_id FK
        INT semester
        INT credits
        INT lecture_hours
        INT tutorial_hours
        INT practical_hours
        ENUM type
    }

    ALLOCATION {
        BIGINT id PK
        BIGINT faculty_id FK
        BIGINT subject_id FK
        VARCHAR academic_year
        VARCHAR section
        DATE allocated_on
    }

    ADMIN_USER {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR full_name
        VARCHAR role
        BOOLEAN active
    }
```

---

## 3. Layered Spring 6 MVC Architecture

```mermaid
flowchart LR
    Browser["Browser<br/>JSP + JSTL + Bootstrap 5<br/>theme.css + app.js + Chart.js"]
    Dispatcher["DispatcherServlet<br/>(AppInitializer / WebMvcConfig)"]
    Auth["AuthInterceptor<br/>(Session Guard)"]
    Ctrl["MVC Controllers<br/>Auth, Dashboard, Dept,<br/>Faculty, Subject, Allocation, Report"]
    Advice["@ControllerAdvice<br/>GlobalExceptionHandler (404/500)<br/>GlobalModelAttributesAdvice"]
    Svc["@Service Layer (@Transactional)<br/>WorkloadService (Single Source of Truth)<br/>Dept, Faculty, Subject, Allocation, Report, Auth"]
    Dao["@Repository DAO Layer<br/>NamedParameterJdbcTemplate<br/>PreparedStatements + RowMappers"]
    DB[("HikariCP Pool -> MySQL 8.4<br/>faculty_workload")]

    Browser --> Dispatcher --> Auth --> Ctrl
    Dispatcher -.-> Advice
    Ctrl --> Svc --> Dao --> DB
```

---

## 4. Design System & Screen References

* **Design Specification:** [design/DESIGN.md](design/DESIGN.md)
* **Screen-to-Route Mapping:** [design/SCREENS.md](design/SCREENS.md)
* **Professor 5-Minute Live Demo Script:** [docs/DEMO_SCRIPT.md](docs/DEMO_SCRIPT.md)
* **Architecture & Business Rules Context:** [Context.md](Context.md)

### Exported Stitch Visual References (`design/stitch/`)
| Screen | Reference Screenshot | Production Route |
|---|---|---|
| Admin Login | [01-login.png](design/stitch/01-login.png) | `GET /login` |
| Dashboard (Light) | [02-dashboard-light.png](design/stitch/02-dashboard-light.png) | `GET /dashboard` |
| Dashboard (Dark) | [02b-dashboard-dark.png](design/stitch/02b-dashboard-dark.png) | `GET /dashboard` (`Dark` toggle) |
| Dashboard (Mobile) | [02c-dashboard-mobile.png](design/stitch/02c-dashboard-mobile.png) | `GET /dashboard` (`<768px`) |
| Faculty Directory | [03-faculty-list.png](design/stitch/03-faculty-list.png) | `GET /faculty` |
| Add/Edit Faculty Form | [04-faculty-form.png](design/stitch/04-faculty-form.png) | `GET /faculty/new` |
| Faculty Detail & Workload Meter | [05-faculty-detail.png](design/stitch/05-faculty-detail.png) | `GET /faculty/{id}` |
| Academic Departments | [06-departments.png](design/stitch/06-departments.png) | `GET /departments` |
| Course & Subject Catalog | [07-subject-list.png](design/stitch/07-subject-list.png) | `GET /subjects` |
| Add/Edit Subject Form | [08-subject-form.png](design/stitch/08-subject-form.png) | `GET /subjects/new` |
| Guided Subject Allocation | [09-allocation-guided.png](design/stitch/09-allocation-guided.png) | `GET /allocations/assign` |
| Course Allocations Directory | [10-allocation-list.png](design/stitch/10-allocation-list.png) | `GET /allocations` |
| Faculty-Wise Workload Report | [11-report-faculty-workload.png](design/stitch/11-report-faculty-workload.png) | `GET /reports/faculty` |
| Department-Wise Workload Report | [12-report-department-workload.png](design/stitch/12-report-department-workload.png) | `GET /reports/departments` |
| Error 404 / 500 View | [14-error-404-500.png](design/stitch/14-error-404-500.png) | Handled via `GlobalExceptionHandler` |

---

## 5. Prerequisites, Setup & Running Locally

### Prerequisites
* **JDK 17** (Eclipse Temurin 17+)
* **Apache Maven 3.9+**
* **MySQL Server 8.x** (`localhost:3306`)
* **Apache Tomcat 10.1.x** (`jakarta.*` namespace, port `8080`)

### Step 1: Initialize MySQL 8 Database
1. Start MySQL 8 (`3306`).
2. Load schema and seed dataset (**4 departments, 12 faculty, 25 subjects, 20 allocations, 1 BCrypt admin user**):
   ```bash
   mysql -u root -p < db/schema.sql
   mysql -u root -p faculty_workload < db/seed.sql
   ```
3. Ensure application user permissions match `src/main/resources/db.properties` (`src/main/resources/db.properties.example`):
   ```sql
   CREATE USER IF NOT EXISTS 'fwms_user'@'localhost' IDENTIFIED BY 'Fwms@2026';
   GRANT ALL PRIVILEGES ON faculty_workload.* TO 'fwms_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

### Step 2: Run Unit Tests & Package WAR
```bash
mvn clean test package
```
* Executes **JUnit 5 + Mockito** test suites (`WorkloadServiceImplTest`, `AllocationServiceImplTest`, `AuthServiceImplTest`).
* Produces deployable artifact: `target/faculty-workload.war`.

### Step 3: Deploy to Apache Tomcat 10.1 & Browse
1. Copy `target/faculty-workload.war` into `<CATALINA_HOME>/webapps/faculty-workload.war`.
2. Start Tomcat (`<CATALINA_HOME>\bin\catalina.bat run` or `startup.bat`).
3. Open your browser at:
   ```
   http://localhost:8080/faculty-workload/
   ```
4. Sign in with seeded administrator credentials:
   * **Username:** `admin`
   * **Password:** `Admin@2026`
