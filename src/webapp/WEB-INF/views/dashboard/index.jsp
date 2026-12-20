<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Dashboard</h1>
    </div>
    <div class="d-flex flex-wrap align-items-center gap-2">
        <form method="get" action="${ctx}/dashboard" class="d-flex align-items-center gap-2">
            <label for="dashboardYearSelect" class="visually-hidden">Academic Year</label>
            <select id="dashboardYearSelect"
                    name="academicYear"
                    class="form-select font-mono-num"
                    data-auto-submit-form>
                <c:forEach items="${academicYears}" var="yr">
                    <option value="${fn:escapeXml(yr)}" ${overview.academicYear == yr ? 'selected' : ''}>
                        AY <c:out value="${yr}" />
                    </option>
                </c:forEach>
            </select>
        </form>
        <a href="${ctx}/allocations/assign?academicYear=${fn:escapeXml(overview.academicYear)}"
           class="btn btn-fwms-primary">
            <fwms:icon name="plus" size="16" />
            <span>Assign Subjects</span>
        </a>
    </div>
</div>

<%-- Top 4 KPI Cards --%>
<section class="row g-3 mb-4" aria-label="Institutional Workload KPIs">
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Active Teachers</span>
                <fwms:icon name="users" size="16" />
            </div>
            <div class="fwms-kpi-value"><c:out value="${overview.activeFacultyCount}" /></div>
            <div class="fwms-kpi-meta">
                Across <c:out value="${overview.departmentCount}" /> departments
            </div>
        </div>
    </div>

    <div class="col-12 col-sm-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Subjects Assigned</span>
                <fwms:icon name="book" size="16" />
            </div>
            <div class="fwms-kpi-value">
                <c:out value="${overview.allocatedDistinctSubjectsCount}" />
                <span class="fs-6 fw-normal text-muted">/ <c:out value="${overview.totalSubjectsCount}" /></span>
            </div>
            <div class="fwms-kpi-meta">For AY <c:out value="${overview.academicYear}" /></div>
        </div>
    </div>

    <div class="col-12 col-sm-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Avg Utilization</span>
                <fwms:icon name="bar-chart" size="16" />
            </div>
            <div class="fwms-kpi-value">
                <fmt:formatNumber value="${overview.avgUtilizationPct}" maxFractionDigits="1" minFractionDigits="1" />%
            </div>
            <div class="fwms-kpi-meta">Target: 70%–100%</div>
        </div>
    </div>

    <div class="col-12 col-sm-6 col-xl-3">
        <div class="fwms-kpi-card">
            <div class="fwms-kpi-label">
                <span>Overloaded</span>
                <fwms:icon name="alert-triangle" size="16" />
            </div>
            <div class="fwms-kpi-value"
                 style="color: ${overview.overloadedFacultyCount > 0 ? 'var(--status-over-text)' : 'var(--color-text)'};">
                <c:out value="${overview.overloadedFacultyCount}" />
            </div>
            <div class="fwms-kpi-meta">
                <c:choose>
                    <c:when test="${overview.overloadedFacultyCount > 0}">
                        <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(overview.academicYear)}&amp;status=OVERLOADED"
                           style="color: var(--status-over-text); font-weight: 600;">
                            Review overloaded &rarr;
                        </a>
                    </c:when>
                    <c:otherwise>
                        <span style="color: var(--status-optimal-text); font-weight: 600;">All within limits</span>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</section>

<%-- Middle Split: Department Workload Chart + Unallocated Subjects --%>
<div class="row g-4 mb-4">
    <div class="col-12 col-xl-7">
        <div class="fwms-card h-100">
            <div class="fwms-card-header">
                <h2 class="h6 fw-bold mb-0">Department Workload</h2>
                <a href="${ctx}/reports/departments?academicYear=${fn:escapeXml(overview.academicYear)}"
                   class="small fw-semibold">Department Report</a>
            </div>
            <div class="fwms-card-body">
                <c:choose>
                    <c:when test="${empty overview.departmentDistributions}">
                        <fwms:emptyState title="No Workload Data"
                                         message="Add departments and teachers to view utilization charts."
                                         iconName="bar-chart" />
                    </c:when>
                    <c:otherwise>
                        <div class="fwms-chart-container mb-3">
                            <canvas id="fwmsWorkloadChart"
                                    role="img"
                                    aria-label="Grouped bar chart showing Under-loaded, Optimal, and Overloaded faculty per department"></canvas>
                        </div>

                        <details class="mt-2">
                            <summary class="small text-muted" style="cursor: pointer;">
                                Show numeric table
                            </summary>
                            <div class="table-responsive mt-2">
                                <table class="table table-sm fwms-table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>Department</th>
                                            <th class="text-end">Under</th>
                                            <th class="text-end">Optimal</th>
                                            <th class="text-end">Overloaded</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${overview.departmentDistributions}" var="dist">
                                            <tr data-chart-row
                                                data-dept="${fn:escapeXml(dist.departmentCode)}"
                                                data-under="${dist.underLoadedCount}"
                                                data-optimal="${dist.optimalCount}"
                                                data-over="${dist.overloadedCount}">
                                                <td>
                                                    <a href="${ctx}/departments/${dist.departmentId}" class="fwms-dept-pill text-decoration-none">
                                                        <c:out value="${dist.departmentCode}" />
                                                    </a>
                                                </td>
                                                <td class="text-end font-mono-num"><c:out value="${dist.underLoadedCount}" /></td>
                                                <td class="text-end font-mono-num"><c:out value="${dist.optimalCount}" /></td>
                                                <td class="text-end font-mono-num"><c:out value="${dist.overloadedCount}" /></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </details>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="col-12 col-xl-5">
        <div class="fwms-card h-100 d-flex flex-column justify-content-between">
            <div>
                <div class="fwms-card-header">
                    <h2 class="h6 fw-bold mb-0">Unallocated Subjects</h2>
                    <span class="fwms-badge ${overview.totalUnallocatedSubjectsCount > 0 ? 'fwms-badge-warn' : 'fwms-badge-optimal'} font-mono-num">
                        <c:out value="${overview.totalUnallocatedSubjectsCount}" /> Pending
                    </span>
                </div>
                <div class="fwms-card-body">
                    <c:choose>
                        <c:when test="${empty overview.unallocatedSubjects}">
                            <fwms:emptyState title="All Subjects Assigned"
                                             message="Every subject has at least one assigned teacher for ${overview.academicYear}."
                                             iconName="check-circle" />
                        </c:when>
                        <c:otherwise>
                            <div class="fwms-assign-list">
                                <c:forEach items="${overview.unallocatedSubjects}" var="unalloc">
                                    <div class="fwms-assign-row">
                                        <div class="min-w-0">
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="fwms-badge-code"><c:out value="${unalloc.subjectCode}" /></span>
                                                <span class="fw-semibold text-truncate"><c:out value="${unalloc.subjectName}" /></span>
                                            </div>
                                            <div class="small text-muted font-mono-num mt-1">
                                                <c:out value="${unalloc.departmentCode}" /> &middot;
                                                <c:out value="${unalloc.totalWeeklyHours}" /> hrs/wk &middot;
                                                Sem <c:out value="${unalloc.semester}" />
                                            </div>
                                        </div>
                                        <a href="${ctx}/allocations/assign?academicYear=${fn:escapeXml(overview.academicYear)}&amp;departmentId=${unalloc.departmentId}&amp;subjectId=${unalloc.subjectId}"
                                           class="btn btn-fwms-outline btn-sm flex-shrink-0">Assign</a>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <div class="fwms-card-header border-top border-bottom-0 justify-content-between">
                <span class="small text-muted">
                    Showing <c:out value="${overview.unallocatedSubjects.size()}" /> of <c:out value="${overview.totalUnallocatedSubjectsCount}" />
                </span>
                <a href="${ctx}/subjects" class="small fw-semibold">All Subjects</a>
            </div>
        </div>
    </div>
</div>

<%-- Top Loaded Teachers --%>
<div class="fwms-card overflow-hidden">
    <div class="fwms-card-header">
        <h2 class="h6 fw-bold mb-0">Top Loaded Teachers</h2>
        <a href="${ctx}/reports/faculty?academicYear=${fn:escapeXml(overview.academicYear)}"
           class="small fw-semibold">Full Workload Report</a>
    </div>

    <c:choose>
        <c:when test="${empty overview.topLoadedFaculty}">
            <fwms:emptyState title="No Workload Recorded"
                             message="Add teachers and assign subjects to view utilization."
                             iconName="users" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive d-none d-md-block">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">Teacher</th>
                            <th scope="col">Department</th>
                            <th scope="col">L / T / P</th>
                            <th scope="col">Utilization</th>
                            <th scope="col" class="text-end">Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${overview.topLoadedFaculty}" var="fac">
                            <tr>
                                <td>
                                    <a href="${ctx}/faculty/${fac.facultyId}" class="fw-semibold text-body">
                                        <c:out value="${fac.fullName}" />
                                    </a>
                                    <div class="small text-muted font-mono-num"><c:out value="${fac.employeeCode}" /></div>
                                </td>
                                <td>
                                    <a href="${ctx}/departments/${fac.departmentId}" class="fwms-dept-pill text-decoration-none">
                                        <c:out value="${fac.departmentCode}" />
                                    </a>
                                </td>
                                <td class="font-mono-num text-nowrap">
                                    <c:out value="${fac.lectureHours}" /> /
                                    <c:out value="${fac.tutorialHours}" /> /
                                    <c:out value="${fac.practicalHours}" />
                                </td>
                                <td>
                                    <fwms:workloadBar assignedHours="${fac.assignedHours}"
                                                      maxHours="${fac.maxWeeklyHours}"
                                                      utilizationPct="${fac.utilizationPct}"
                                                      status="${fac.workloadStatus.name()}" />
                                </td>
                                <td class="text-end">
                                    <fwms:statusBadge status="${fac.workloadStatus.name()}" />
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="d-md-none p-3 d-flex flex-column gap-3">
                <c:forEach items="${overview.topLoadedFaculty}" var="fac">
                    <div class="fwms-stat-item">
                        <div class="d-flex justify-content-between align-items-center gap-2 mb-2">
                            <a href="${ctx}/faculty/${fac.facultyId}" class="fw-bold text-body">
                                <c:out value="${fac.fullName}" />
                            </a>
                            <fwms:statusBadge status="${fac.workloadStatus.name()}" />
                        </div>
                        <fwms:workloadBar assignedHours="${fac.assignedHours}"
                                          maxHours="${fac.maxWeeklyHours}"
                                          utilizationPct="${fac.utilizationPct}"
                                          status="${fac.workloadStatus.name()}" />
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../layout/footer.jspf" %>
