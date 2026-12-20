<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<%-- Print-only Official Institutional Header --%>
<div class="fwms-print-header">
    <h1 class="h4 fw-bold mb-1">Faculty Workload Management System &mdash; Department-Wise Workload Report</h1>
    <div class="small text-muted">
        Academic Year: <strong><c:out value="${report.academicYear()}" /></strong>
        &bull; Departments Shown: <strong><c:out value="${report.totalDepartments()}" /></strong>
        &bull; Total Weekly Hours: <strong><c:out value="${report.totalHours()}" /> hrs/wk</strong>
    </div>
</div>

<div class="fwms-page-header no-print">
    <div>
        <h1 class="fwms-page-title">Department Workload Report</h1>
    </div>
    <div class="d-flex flex-wrap align-items-center gap-2">
        <div class="fwms-view-tabs" role="tablist" aria-label="Report Views">
            <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}"
               class="fwms-view-tab">By Teacher</a>
            <a href="${ctx}/reports/departments?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}"
               class="fwms-view-tab active" aria-current="page">By Department</a>
        </div>
        <a href="${ctx}/reports/departments/export.csv?${fn:startsWith(exportQuerySuffix, '&') ? fn:substringAfter(exportQuerySuffix, '&') : exportQuerySuffix}"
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

<%-- Filters Bar --%>
<section class="fwms-filter-card no-print" aria-label="Filter Department Workload Report">
    <form method="get" action="${ctx}/reports/departments" class="row g-2 align-items-end">
        <input type="hidden" name="sortBy" value="${fn:escapeXml(criteria.sortBy)}" />
        <input type="hidden" name="sortDir" value="${fn:escapeXml(criteria.sortDir)}" />

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="deptReportYear" class="form-label">Academic Year</label>
            <select id="deptReportYear" name="academicYear" class="form-select font-mono-num">
                <option value="ALL" ${criteria.academicYear == 'ALL' ? 'selected' : ''}>All Academic Years</option>
                <c:forEach items="${academicYears}" var="yr">
                    <option value="${fn:escapeXml(yr)}" ${report.academicYear() == yr ? 'selected' : ''}>
                        <c:out value="${yr}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="deptReportFilter" class="form-label">Department</label>
            <select id="deptReportFilter" name="departmentId" class="form-select">
                <option value="">All Departments</option>
                <c:forEach items="${departments}" var="dept">
                    <option value="${dept.id}" ${criteria.departmentId == dept.id ? 'selected' : ''}>
                        <c:out value="${dept.code}" /> — <c:out value="${dept.name}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-12 col-sm-4 col-lg-3">
            <label for="deptReportStatus" class="form-label">Health Status</label>
            <select id="deptReportStatus" name="status" class="form-select">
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
            <a href="${ctx}/reports/departments" class="btn btn-fwms-outline">
                <fwms:icon name="rotate-ccw" size="14" />
                <span>Reset</span>
            </a>
        </div>
    </form>
</section>

<%-- Summary KPI Strip (Stitch 12-report-department-workload) --%>
<section class="row g-3 mb-4" aria-label="Department Report Totals">
    <div class="col-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Total Active Faculty</span>
                <fwms:icon name="users" size="16" />
            </div>
            <div class="fwms-kpi-value"><c:out value="${report.totalFaculty()}" /></div>
            <div class="fwms-kpi-meta">Across <c:out value="${report.totalDepartments()}" /> departments</div>
        </div>
    </div>

    <div class="col-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Allocated Subjects</span>
                <fwms:icon name="book" size="16" />
            </div>
            <div class="fwms-kpi-value"><c:out value="${report.totalAllocatedSubjects()}" /></div>
            <div class="fwms-kpi-meta">Of <c:out value="${report.totalCatalogSubjects()}" /> catalog subjects</div>
        </div>
    </div>

    <div class="col-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Total Weekly Hours</span>
                <fwms:icon name="clock" size="16" />
            </div>
            <div class="fwms-kpi-value">
                <c:out value="${report.totalHours()}" /> <span class="fs-6 fw-normal text-muted">hrs/wk</span>
            </div>
            <div class="fwms-kpi-meta">Academic Year <c:out value="${report.academicYear()}" /></div>
        </div>
    </div>

    <div class="col-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Institutional Avg Load</span>
                <fwms:icon name="bar-chart" size="16" />
            </div>
            <div class="fwms-kpi-value">
                <fmt:formatNumber value="${report.overallAvgWorkloadPerFaculty()}" maxFractionDigits="1" minFractionDigits="1" />
                <span class="fs-6 fw-normal text-muted">hrs/faculty</span>
            </div>
            <div class="fwms-kpi-meta">
                Mean util: <fmt:formatNumber value="${report.overallAvgUtilizationPct()}" maxFractionDigits="1" minFractionDigits="1" />%
            </div>
        </div>
    </div>
</section>

<%-- Department Summary Table --%>
<div class="fwms-card overflow-hidden">
    <div class="fwms-card-header">
        <h2 class="h6 fw-bold mb-0">Department Breakdown</h2>
        <div class="d-flex flex-wrap gap-3 small">
            <span class="d-inline-flex align-items-center gap-1">
                <span class="fwms-ltp-dot" style="background-color: var(--status-under-text);"></span> Under-loaded
            </span>
            <span class="d-inline-flex align-items-center gap-1">
                <span class="fwms-ltp-dot" style="background-color: var(--status-optimal-text);"></span> Optimal
            </span>
            <span class="d-inline-flex align-items-center gap-1">
                <span class="fwms-ltp-dot" style="background-color: var(--status-over-text);"></span> Overloaded
            </span>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty report.rows()}">
            <fwms:emptyState title="No Matching Department Records"
                             message="Try clearing department or status filters to inspect all academic departments."
                             iconName="building"
                             resetLabel="Reset Filters"
                             resetUrl="${ctx}/reports/departments" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">
                                <a href="${ctx}/reports/departments?sortBy=code&amp;sortDir=${(empty criteria.sortBy || criteria.sortBy == 'code') && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${(empty criteria.sortBy || criteria.sortBy == 'code') ? 'active' : ''}">
                                    <span>Code</span>
                                    <fwms:icon name="${(empty criteria.sortBy || criteria.sortBy == 'code') ? (criteria.sortDir == 'desc' ? 'arrow-down' : 'arrow-up') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <a href="${ctx}/reports/departments?sortBy=departmentName&amp;sortDir=${criteria.sortBy == 'departmentName' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${criteria.sortBy == 'departmentName' ? 'active' : ''}">
                                    <span>Department Name &amp; HOD</span>
                                    <fwms:icon name="${criteria.sortBy == 'departmentName' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/departments?sortBy=facultyCount&amp;sortDir=${criteria.sortBy == 'facultyCount' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'facultyCount' ? 'active' : ''}">
                                    <span>Faculty</span>
                                    <fwms:icon name="${criteria.sortBy == 'facultyCount' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/departments?sortBy=allocatedCount&amp;sortDir=${criteria.sortBy == 'allocatedCount' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'allocatedCount' ? 'active' : ''}">
                                    <span>Subjects</span>
                                    <fwms:icon name="${criteria.sortBy == 'allocatedCount' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/departments?sortBy=totalHours&amp;sortDir=${criteria.sortBy == 'totalHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'totalHours' ? 'active' : ''}">
                                    <span>Total Weekly Hrs</span>
                                    <fwms:icon name="${criteria.sortBy == 'totalHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">
                                <a href="${ctx}/reports/departments?sortBy=avgWorkload&amp;sortDir=${criteria.sortBy == 'avgWorkload' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link justify-content-end ${criteria.sortBy == 'avgWorkload' ? 'active' : ''}">
                                    <span>Avg Hrs / Faculty</span>
                                    <fwms:icon name="${criteria.sortBy == 'avgWorkload' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <a href="${ctx}/reports/departments?sortBy=overloadedPct&amp;sortDir=${criteria.sortBy == 'overloadedPct' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                   class="fwms-sort-link ${criteria.sortBy == 'overloadedPct' ? 'active' : ''}">
                                    <span>Distribution (% Under / Opt / Over)</span>
                                    <fwms:icon name="${criteria.sortBy == 'overloadedPct' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">Health</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${report.rows()}" var="row">
                            <tr>
                                <td>
                                    <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}&amp;departmentId=${row.departmentId}"
                                       class="fwms-badge-code text-decoration-none">
                                        <c:out value="${row.departmentCode}" />
                                    </a>
                                </td>
                                <td>
                                    <div class="fw-semibold">
                                        <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(empty criteria.academicYear ? report.academicYear() : criteria.academicYear)}&amp;departmentId=${row.departmentId}"
                                           class="text-body">
                                            <c:out value="${row.departmentName}" />
                                        </a>
                                    </div>
                                    <div class="small text-muted">
                                        HOD: <c:out value="${empty row.hodName ? '—' : row.hodName}" />
                                    </div>
                                </td>
                                <td class="text-end font-mono-num fw-semibold"><c:out value="${row.facultyCount}" /></td>
                                <td class="text-end font-mono-num">
                                    <strong><c:out value="${row.allocatedCount}" /></strong>
                                    <span class="small text-muted">/ <c:out value="${row.subjectCount}" /></span>
                                </td>
                                <td class="text-end font-mono-num fw-bold"><c:out value="${row.totalHours}" /> hrs</td>
                                <td class="text-end font-mono-num">
                                    <fmt:formatNumber value="${row.avgWorkloadPerFaculty}" maxFractionDigits="1" minFractionDigits="1" /> hrs
                                </td>
                                <td>
                                    <div class="fwms-dist-bar mb-1" aria-hidden="true">
                                        <div class="fwms-dist-under" style="width: ${row.underLoadedPct}%;"></div>
                                        <div class="fwms-dist-opt" style="width: ${row.optimalPct}%;"></div>
                                        <div class="fwms-dist-over" style="width: ${row.overloadedPct}%;"></div>
                                    </div>
                                    <div class="small font-mono-num text-muted text-nowrap">
                                        <fmt:formatNumber value="${row.underLoadedPct}" maxFractionDigits="0" />% Under &bull;
                                        <fmt:formatNumber value="${row.optimalPct}" maxFractionDigits="0" />% Opt &bull;
                                        <fmt:formatNumber value="${row.overloadedPct}" maxFractionDigits="0" />% Over
                                    </div>
                                </td>
                                <td class="text-end">
                                    <fwms:statusBadge status="${row.healthStatus.name()}" />
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr class="fwms-totals-row">
                            <td>TOTAL</td>
                            <td>All <c:out value="${report.totalDepartments()}" /> Department(s)</td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalFaculty()}" /></td>
                            <td class="text-end font-mono-num">
                                <c:out value="${report.totalAllocatedSubjects()}" /> / <c:out value="${report.totalCatalogSubjects()}" />
                            </td>
                            <td class="text-end font-mono-num"><c:out value="${report.totalHours()}" /> hrs</td>
                            <td class="text-end font-mono-num">
                                <fmt:formatNumber value="${report.overallAvgWorkloadPerFaculty()}" maxFractionDigits="1" minFractionDigits="1" /> hrs
                            </td>
                            <td class="small font-mono-num">
                                <fmt:formatNumber value="${report.overallUnderLoadedPct()}" maxFractionDigits="1" minFractionDigits="1" />% Under &bull;
                                <fmt:formatNumber value="${report.overallOptimalPct()}" maxFractionDigits="1" minFractionDigits="1" />% Opt &bull;
                                <fmt:formatNumber value="${report.overallOverloadedPct()}" maxFractionDigits="1" minFractionDigits="1" />% Over
                            </td>
                            <td class="text-end small text-muted">Institutional</td>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../layout/footer.jspf" %>
