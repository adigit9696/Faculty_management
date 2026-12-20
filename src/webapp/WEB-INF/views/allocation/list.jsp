<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Allocations</h1>
    </div>
    <div class="d-flex flex-wrap align-items-center gap-3">
        <div class="fwms-view-tabs" role="tablist" aria-label="Allocation Views">
            <a href="${ctx}/allocations/assign" class="fwms-view-tab">Assign Subjects</a>
            <a href="${ctx}/allocations" class="fwms-view-tab active" aria-current="page">All Allocations</a>
        </div>
    </div>
</div>

<c:if test="${not empty blockingErrorBanner}">
    <div class="fwms-error-summary alert-dismissible fade show d-flex align-items-start justify-content-between gap-3"
         role="alert">
        <div class="d-flex align-items-start gap-2">
            <fwms:icon name="alert-triangle" size="18" cssClass="mt-1 flex-shrink-0" />
            <div class="small"><c:out value="${blockingErrorBanner}" /></div>
        </div>
        <button type="button" class="btn-close flex-shrink-0" data-bs-dismiss="alert" aria-label="Dismiss error banner"></button>
    </div>
</c:if>

<%-- Department Pills + Compact Filters --%>
<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
    <nav class="fwms-filter-pills" aria-label="Filter allocations by department">
        <a href="${ctx}/allocations" class="fwms-filter-pill ${empty criteria.departmentId ? 'active' : ''}">All</a>
        <c:forEach items="${departments}" var="dept">
            <a href="${ctx}/allocations?departmentId=${dept.id}"
               class="fwms-filter-pill ${criteria.departmentId == dept.id ? 'active' : ''}"
               title="${fn:escapeXml(dept.name)}">
                <c:out value="${dept.code}" />
            </a>
        </c:forEach>
    </nav>

    <form method="get" action="${ctx}/allocations" class="d-flex flex-wrap align-items-center gap-2">
        <c:if test="${not empty criteria.departmentId}">
            <input type="hidden" name="departmentId" value="${criteria.departmentId}" />
        </c:if>
        <input type="hidden" name="sortBy" value="${fn:escapeXml(criteria.sortBy)}" />
        <input type="hidden" name="sortDir" value="${fn:escapeXml(criteria.sortDir)}" />

        <div class="fwms-search-group">
            <span class="fwms-search-icon">
                <fwms:icon name="search" size="15" />
            </span>
            <input type="search"
                   name="keyword"
                   value="${fn:escapeXml(criteria.keyword)}"
                   class="form-control form-control-sm"
                   style="min-width: 210px;"
                   aria-label="Search teacher or subject"
                   placeholder="Search teacher or subject..." />
        </div>

        <select name="academicYear" class="form-select form-select-sm font-mono-num" style="width: auto;" aria-label="Filter by academic year" data-auto-submit-form>
            <option value="">All Years</option>
            <c:forEach items="${academicYears}" var="yr">
                <option value="${fn:escapeXml(yr)}" ${criteria.academicYear == yr ? 'selected' : ''}>
                    <c:out value="${yr}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="btn btn-fwms-outline btn-sm">Search</button>
        <c:if test="${criteria.filtered}">
            <a href="${ctx}/allocations" class="btn btn-fwms-outline btn-sm">Reset</a>
        </c:if>
    </form>
</div>

<c:choose>
    <c:when test="${empty result.items}">
        <div class="fwms-card">
            <fwms:emptyState title="${criteria.filtered ? 'No matching allocations found' : 'No subjects allocated yet'}"
                             message="${criteria.filtered ? 'Try resetting your filters.' : 'Start assigning subjects to teachers in the workspace.'}"
                             iconName="git-branch"
                             resetLabel="Reset Filters"
                             resetUrl="${criteria.filtered ? ctx.concat('/allocations') : ''}"
                             actionLabel="Assign Subjects"
                             actionUrl="${ctx}/allocations/assign" />
        </div>
    </c:when>
    <c:otherwise>
        <div class="d-none d-md-block">
            <fwms:dataTable>
                <jsp:attribute name="footerContent">
                    <fwms:pagination currentPage="${result.page}"
                                     totalPages="${result.totalPages}"
                                     totalItems="${result.totalItems}"
                                     pageSize="${result.size}"
                                     baseUrl="${ctx}/allocations"
                                     querySuffix="${paginationQuerySuffix}" />
                </jsp:attribute>
                <jsp:body>
                    <table class="table fwms-table align-middle">
                        <thead>
                            <tr>
                                <th scope="col">
                                    <a href="${ctx}/allocations?sortBy=subject&amp;sortDir=${criteria.sortBy == 'subject' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'subject' ? 'active' : ''}">
                                        <span>Subject</span>
                                        <fwms:icon name="${criteria.sortBy == 'subject' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">Section</th>
                                <th scope="col">
                                    <a href="${ctx}/allocations?sortBy=department&amp;sortDir=${criteria.sortBy == 'department' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'department' ? 'active' : ''}">
                                        <span>Dept</span>
                                        <fwms:icon name="${criteria.sortBy == 'department' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/allocations?sortBy=hours&amp;sortDir=${criteria.sortBy == 'hours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'hours' ? 'active' : ''}">
                                        <span>Hours</span>
                                        <fwms:icon name="${criteria.sortBy == 'hours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/allocations?sortBy=faculty&amp;sortDir=${criteria.sortBy == 'faculty' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'faculty' ? 'active' : ''}">
                                        <span>Teacher</span>
                                        <fwms:icon name="${criteria.sortBy == 'faculty' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">Year</th>
                                <th scope="col" class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${result.items}" var="item">
                                <c:set var="utilClass"
                                       value="${item.facultyWorkloadStatus.name() == 'OVERLOADED' ? 'fwms-badge-over' : (item.facultyWorkloadStatus.name() == 'OPTIMAL' ? 'fwms-badge-optimal' : 'fwms-badge-under')}" />
                                <tr>
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <span class="fwms-badge-code"><c:out value="${item.subjectCode}" /></span>
                                            <span class="fw-semibold"><c:out value="${item.subjectName}" /></span>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="fwms-section-pill">Sec <c:out value="${item.section}" /></span>
                                    </td>
                                    <td>
                                        <a href="${ctx}/departments/${item.departmentId}" class="fwms-dept-pill text-decoration-none">
                                            <c:out value="${item.departmentCode}" />
                                        </a>
                                    </td>
                                    <td class="font-mono-num text-nowrap">
                                        <strong><c:out value="${item.totalHours}" /> hrs</strong>
                                        <span class="small text-muted">(<c:out value="${item.ltpDisplay}" />)</span>
                                    </td>
                                    <td>
                                        <div class="d-flex align-items-center justify-content-between gap-2">
                                            <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;facultyId=${item.facultyId}"
                                               class="fw-semibold text-body">
                                                <c:out value="${item.facultyName}" />
                                            </a>
                                            <span class="fwms-badge ${utilClass} font-mono-num">
                                                <fmt:formatNumber value="${item.facultyUtilizationPct}" maxFractionDigits="0" />%
                                            </span>
                                        </div>
                                    </td>
                                    <td class="font-mono-num text-nowrap">
                                        <c:out value="${item.academicYear}" />
                                    </td>
                                    <td class="text-end">
                                        <div class="d-inline-flex align-items-center gap-1">
                                            <button type="button"
                                                    class="btn btn-fwms-outline btn-sm py-1 px-2"
                                                    data-reassign-trigger="true"
                                                    data-reassign-action="${ctx}/allocations/${item.id}/reassign"
                                                    data-reassign-subject="${fn:escapeXml(item.subjectCode)} — ${fn:escapeXml(item.subjectName)} (Sec ${fn:escapeXml(item.section)}, ${item.totalHours} hrs/wk)"
                                                    data-reassign-holder="${fn:escapeXml(item.facultyName)} (${fn:escapeXml(item.employeeCode)})"
                                                    data-reassign-current-faculty-id="${item.facultyId}"
                                                    data-reassign-redirect="list"
                                                    aria-label="Reassign ${fn:escapeXml(item.subjectCode)} Section ${fn:escapeXml(item.section)}">
                                                Reassign
                                            </button>
                                            <button type="button"
                                                    class="fwms-icon-btn fwms-icon-btn-danger"
                                                    title="Remove allocation"
                                                    aria-label="Remove allocation ${fn:escapeXml(item.subjectCode)} Section ${fn:escapeXml(item.section)}"
                                                    data-confirm-trigger="true"
                                                    data-confirm-variant="danger"
                                                    data-confirm-title="Remove Allocation?"
                                                    data-confirm-message="Remove ${fn:escapeXml(item.subjectCode)} (Sec ${fn:escapeXml(item.section)}, ${item.totalHours} hrs/wk) from ${fn:escapeXml(item.facultyName)}?"
                                                    data-confirm-btn-text="Remove"
                                                    data-confirm-action="${ctx}/allocations/${item.id}/delete">
                                                <fwms:icon name="trash" size="16" />
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </jsp:body>
            </fwms:dataTable>
        </div>

        <div class="d-md-none d-flex flex-column gap-3">
            <c:forEach items="${result.items}" var="item">
                <article class="fwms-mobile-card">
                    <div class="d-flex align-items-center justify-content-between gap-2 mb-2">
                        <div class="d-flex align-items-center gap-2">
                            <span class="fwms-badge-code"><c:out value="${item.subjectCode}" /></span>
                            <span class="fwms-section-pill">Sec <c:out value="${item.section}" /></span>
                        </div>
                        <span class="fwms-hours-badge"><c:out value="${item.totalHours}" /> hrs/wk</span>
                    </div>
                    <h2 class="h6 fw-bold mb-1"><c:out value="${item.subjectName}" /></h2>
                    <div class="small text-muted mb-3">
                        <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;facultyId=${item.facultyId}" class="fw-semibold text-body">
                            <c:out value="${item.facultyName}" />
                        </a>
                        &middot; <c:out value="${item.departmentCode}" /> &middot; <c:out value="${item.academicYear}" />
                    </div>
                    <div class="d-flex justify-content-end gap-2">
                        <button type="button"
                                class="btn btn-fwms-outline btn-sm fwms-touch-target"
                                data-reassign-trigger="true"
                                data-reassign-action="${ctx}/allocations/${item.id}/reassign"
                                data-reassign-subject="${fn:escapeXml(item.subjectCode)} — ${fn:escapeXml(item.subjectName)} (Sec ${fn:escapeXml(item.section)})"
                                data-reassign-holder="${fn:escapeXml(item.facultyName)} (${fn:escapeXml(item.employeeCode)})"
                                data-reassign-current-faculty-id="${item.facultyId}"
                                data-reassign-redirect="list">
                            Reassign
                        </button>
                        <button type="button"
                                class="fwms-icon-btn fwms-icon-btn-danger fwms-touch-target"
                                aria-label="Remove allocation"
                                data-confirm-trigger="true"
                                data-confirm-variant="danger"
                                data-confirm-title="Remove Allocation?"
                                data-confirm-message="Remove ${fn:escapeXml(item.subjectCode)} (Sec ${fn:escapeXml(item.section)}) from ${fn:escapeXml(item.facultyName)}?"
                                data-confirm-btn-text="Remove"
                                data-confirm-action="${ctx}/allocations/${item.id}/delete">
                            <fwms:icon name="trash" size="18" />
                        </button>
                    </div>
                </article>
            </c:forEach>

            <div class="fwms-card">
                <fwms:pagination currentPage="${result.page}"
                                 totalPages="${result.totalPages}"
                                 totalItems="${result.totalItems}"
                                 pageSize="${result.size}"
                                 baseUrl="${ctx}/allocations"
                                 querySuffix="${paginationQuerySuffix}" />
            </div>
        </div>
    </c:otherwise>
</c:choose>

<fwms:reassignModal candidates="${activeFacultyList}" />

<%@ include file="../layout/footer.jspf" %>
