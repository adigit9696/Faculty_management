<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<%-- Print-only Official Institutional Header --%>
<div class="fwms-print-header">
    <h1 class="h4 fw-bold mb-1">Faculty Workload Management System &mdash; Faculty-Wise Workload Report</h1>
    <div class="small text-muted">
        Academic Year: <strong><c:out value="${report.academicYear()}" /></strong>
        &bull; Total Faculty Shown: <strong><c:out value="${report.totalFaculty()}" /></strong>
        &bull; Institutional Aggregate Utilization:
        <strong><fmt:formatNumber value="${report.overallUtilizationPct()}" maxFractionDigits="1" minFractionDigits="1" />%</strong>
    </div>
</div>

<div class="fwms-page-header no-print">
    <div>
        <h1 class="fwms-page-title">Faculty Workload Report</h1>
    </div>
    <div class="d-flex flex-wrap align-items-center gap-2">
        <div class="fwms-view-tabs" role="tablist" aria-label="Report Views">
            <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}"
               class="fwms-view-tab active" aria-current="page">By Teacher</a>
            <a href="${ctx}/reports/departments?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}"
               class="fwms-view-tab">By Department</a>
        </div>
        <a href="${ctx}/reports/faculty/export.csv?${fn:startsWith(exportQuerySuffix, '&') ? fn:substringAfter(exportQuerySuffix, '&') : exportQuerySuffix}"
           class="btn btn-fwms-outline btn-sm">
            <fwms:icon name="download" size="15" />
            <span>CSV</span>
        </a>
        <button type="button" class="btn btn-fwms-primary btn-sm" data-print-trigger>
            <fwms:icon name="printer" size="15" />
            <span>Print</span>
        </button>
    </div>
</div>

<%-- Multi-Facet Filter Bar (Stitch 11-report-faculty-workload) --%>
<section class="fwms-filter-card no-print" aria-label="Filter Faculty Workload Report">
    <form method="get" action="${ctx}/reports/faculty" class="row g-2 align-items-end">
        <input type="hidden" name="sortBy" value="${fn:escapeXml(criteria.sortBy)}" />
        <input type="hidden" name="sortDir" value="${fn:escapeXml(criteria.sortDir)}" />

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="reportYear" class="form-label">Academic Year</label>
            <select id="reportYear" name="academicYear" class="form-select font-mono-num">
                <option value="ALL" ${criteria.academicYear == 'ALL' ? 'selected' : ''}>All Academic Years</option>
                <c:forEach items="${academicYears}" var="yr">
                    <option value="${fn:escapeXml(yr)}" ${report.academicYear() == yr ? 'selected' : ''}>
                        <c:out value="${yr}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="reportDept" class="form-label">Department</label>
            <select id="reportDept" name="departmentId" class="form-select">
                <option value="">All Departments</option>
                <c:forEach items="${departments}" var="dept">
                    <option value="${dept.id}" ${criteria.departmentId == dept.id ? 'selected' : ''}>
                        <c:out value="${dept.code}" /> — <c:out value="${dept.name}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="reportStatus" class="form-label">Workload Status</label>
            <select id="reportStatus" name="status" class="form-select">
                <option value="">All Statuses</option>
                <c:forEach items="${statuses}" var="st">
                    <option value="${st.name()}" ${criteria.status == st.name() ? 'selected' : ''}>
                        <c:out value="${st.label}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-12 col-lg-3 d-flex gap-2 justify-content-lg-end">
            <button type="submit" class="btn btn-fwms-primary flex-grow-1 flex-lg-grow-0">Apply Filters</button>
            <a href="${ctx}/reports/faculty" class="btn btn-fwms-outline">
                <fwms:icon name="rotate-ccw" size="14" />
                <span>Reset</span>
            </a>
        </div>
    </form>
</section>

<div class="fwms-card overflow-hidden">
    <c:choose>
        <c:when test="${empty report.rows()}">
            <fwms:emptyState title="No Matching Faculty Workload Records"
                             message="Try resetting your department or workload status filter to view the report."
                             iconName="bar-chart"
                             resetLabel="Reset Filters"
                             resetUrl="${ctx}/reports/faculty" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col" class="no-print" style="width: 42px;"><span class="visually-hidden">Expand</span></th>
                            <th scope="col">
                                <a href="${ctx}/reports/faculty?sortBy=fullName&amp;sortDir=${criteria.sortBy == 'fullName' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${criteria.sortBy == 'fullName' ? 'active' : ''}">
                                    <span>Faculty</span>
                                    <fwms:icon name="${criteria.sortBy == 'fullName' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <a href="${ctx}/reports/faculty?sortBy=department&amp;sortDir=${criteria.sortBy == 'department' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${criteria.sortBy == 'department' ? 'active' : ''}">
                                    <span>Dept</span>
                                    <fwms:icon name="${criteria.sortBy == 'department' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=subjectsCount&amp;sortDir=${criteria.sortBy == 'subjectsCount' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'subjectsCount' ? 'active' : ''}">
                                    <span>Subjects</span>
                                    <fwms:icon name="${criteria.sortBy == 'subjectsCount' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=lectureHours&amp;sortDir=${criteria.sortBy == 'lectureHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'lectureHours' ? 'active' : ''}">
                                    <span>L</span>
                                    <fwms:icon name="${criteria.sortBy == 'lectureHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=tutorialHours&amp;sortDir=${criteria.sortBy == 'tutorialHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'tutorialHours' ? 'active' : ''}">
                                    <span>T</span>
                                    <fwms:icon name="${criteria.sortBy == 'tutorialHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=practicalHours&amp;sortDir=${criteria.sortBy == 'practicalHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'practicalHours' ? 'active' : ''}">
                                    <span>P</span>
                                    <fwms:icon name="${criteria.sortBy == 'practicalHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=totalHours&amp;sortDir=${criteria.sortBy == 'totalHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'totalHours' ? 'active' : ''}">
                                    <span>Total Hrs</span>
                                    <fwms:icon name="${criteria.sortBy == 'totalHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/faculty?sortBy=maxHours&amp;sortDir=${criteria.sortBy == 'maxHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'maxHours' ? 'active' : ''}">
                                    <span>Max Hrs</span>
                                    <fwms:icon name="${criteria.sortBy == 'maxHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <a href="${ctx}/reports/faculty?sortBy=utilizationPct&amp;sortDir=${(empty criteria.sortBy || criteria.sortBy == 'utilizationPct') && criteria.sortDir == 'desc' ? 'asc' : 'desc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${(empty criteria.sortBy || criteria.sortBy == 'utilizationPct') ? 'active' : ''}">
                                    <span>Utilization</span>
                                    <fwms:icon name="${(empty criteria.sortBy || criteria.sortBy == 'utilizationPct') ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${report.rows()}" var="row">
                            <tr>
                                <td class="no-print">
                                    <button type="button"
                                            class="fwms-icon-btn fwms-drill-toggle"
                                            data-bs-toggle="collapse"
                                            data-bs-target="#drill-${row.facultyId}"
                                            aria-expanded="false"
                                            aria-controls="drill-${row.facultyId}"
                                            title="Toggle allocated subjects breakdown"
                                            aria-label="Toggle subject breakdown for ${fn:escapeXml(row.fullName)}">
                                        <span class="fwms-chevron-rot">
                                            <fwms:icon name="chevron-right" size="16" />
                                        </span>
                                    </button>
                                </td>
                                <td>
                                    <a href="${ctx}/faculty/${row.facultyId}" class="fw-semibold text-body">
                                        <c:out value="${row.fullName}" />
                                    </a>
                                    <div class="small text-muted font-mono-num"><c:out value="${row.employeeCode}" /></div>
                                </td>
                                <td>
                                    <span class="fwms-dept-pill" title="${fn:escapeXml(row.departmentName)}">
                                        <c:out value="${row.departmentCode}" />
                                    </span>
                                </td>
                                <td class="text-end font-mono-num"><c:out value="${row.subjectsCount}" /></td>
                                <td class="text-end font-mono-num"><c:out value="${row.lectureHours}" /></td>
                                <td class="text-end font-mono-num"><c:out value="${row.tutorialHours}" /></td>
                                <td class="text-end font-mono-num"><c:out value="${row.practicalHours}" /></td>
                                <td class="text-end font-mono-num fw-bold"
                                    style="${row.status.name() == 'OVERLOADED' ? 'color: var(--status-over-text);' : ''}">
                                    <c:out value="${row.totalHours}" />
                                </td>
                                <td class="text-end font-mono-num text-muted"><c:out value="${row.maxHours}" /></td>
                                <td>
                                    <fwms:workloadBar assignedHours="${row.totalHours}"
                                                      maxHours="${row.maxHours}"
                                                      utilizationPct="${row.utilizationPct}"
                                                      status="${row.status.name()}" />
                                </td>
                                <td class="text-end">
                                    <fwms:statusBadge status="${row.status.name()}" />
                                </td>
                            </tr>

                            <%-- Drill-Down Expandable Breakdown Row (Zero N+1) --%>
                            <tr class="collapse fwms-drilldown-row" id="drill-${row.facultyId}">
                                <td colspan="11">
                                    <div class="fwms-drilldown-box">
                                        <div class="d-flex justify-content-between align-items-center mb-2">
                                            <span class="small fw-bold">
                                                Allocated Subjects &mdash; <c:out value="${row.fullName}" />
                                                (<c:out value="${row.subjectsCount}" /> Course<c:if test="${row.subjectsCount != 1}">s</c:if>)
                                            </span>
                                            <span class="small font-mono-num fw-semibold">
                                                Total: <c:out value="${row.totalHours}" /> hrs/wk
                                            </span>
                                        </div>

                                        <c:choose>
                                            <c:when test="${empty row.allocatedSubjects}">
                                                <div class="small text-muted">No courses allocated for <c:out value="${report.academicYear()}" />.</div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="table-responsive">
                                                    <table class="table table-sm fwms-table align-middle mb-0">
                                                        <thead>
                                                            <tr>
                                                                <th>Subject Code &amp; Title</th>
                                                                <th>Year</th>
                                                                <th>Section</th>
                                                                <th>Semester</th>
                                                                <th>Category</th>
                                                                <th>L-T-P</th>
                                                                <th class="text-end">Assigned Hrs</th>
                                                            </tr>
                                                        </thead>
                                                        <tbody>
                                                            <c:forEach items="${row.allocatedSubjects}" var="sub">
                                                                <tr>
                                                                    <td>
                                                                        <span class="fwms-badge-code me-1"><c:out value="${sub.subjectCode}" /></span>
                                                                        <span class="fw-medium"><c:out value="${sub.subjectName}" /></span>
                                                                    </td>
                                                                    <td class="font-mono-num"><c:out value="${sub.academicYear}" /></td>
                                                                    <td><span class="fwms-section-pill">Sec <c:out value="${sub.section}" /></span></td>
                                                                    <td>Sem <c:out value="${sub.semester}" /></td>
                                                                    <td><c:out value="${sub.subjectType.label}" /></td>
                                                                    <td class="font-mono-num"><c:out value="${sub.ltpDisplay}" /></td>
                                                                    <td class="text-end font-mono-num fw-bold"><c:out value="${sub.totalHours}" /> hrs</td>
                                                                </tr>
                                                            </c:forEach>
                                                        </tbody>
                                                    </table>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr class="fwms-totals-row">
                            <td class="no-print"></td>
                            <td colspan="2">
                                Totals / Aggregate (<c:out value="${report.totalFaculty()}" /> Faculty)
                            </td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalSubjects()}" /></td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalLectureHours()}" /></td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalTutorialHours()}" /></td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalPracticalHours()}" /></td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalHours()}" /></td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalMaxHours()}" /></td>
                            <td class="font-mono-num">
                                <fmt:formatNumber value="${report.overallUtilizationPct()}" maxFractionDigits="1" minFractionDigits="1" />%
                            </td>
                            <td class="text-end small text-muted">Aggregate Util.</td>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../layout/footer.jspf" %>
