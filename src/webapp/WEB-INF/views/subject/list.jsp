<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Subjects</h1>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <a href="${ctx}/subjects/new" class="btn btn-fwms-primary">
            <fwms:icon name="plus" size="16" />
            <span>Add Subject</span>
        </a>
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

<%-- One-Click Department Pills + Search & Filters --%>
<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
    <nav class="fwms-filter-pills" aria-label="Filter subjects by department">
        <a href="${ctx}/subjects" class="fwms-filter-pill ${empty criteria.departmentId ? 'active' : ''}">All</a>
        <c:forEach items="${departments}" var="dept">
            <a href="${ctx}/subjects?departmentId=${dept.id}"
               class="fwms-filter-pill ${criteria.departmentId == dept.id ? 'active' : ''}"
               title="${fn:escapeXml(dept.name)}">
                <c:out value="${dept.code}" />
            </a>
        </c:forEach>
    </nav>

    <form method="get" action="${ctx}/subjects" class="d-flex flex-wrap align-items-center gap-2">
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
                   id="subjectKeyword"
                   name="keyword"
                   value="${fn:escapeXml(criteria.keyword)}"
                   class="form-control form-control-sm"
                   style="min-width: 210px;"
                   aria-label="Search by subject code or name"
                   placeholder="Search code or subject..." />
        </div>

        <select name="semester" class="form-select form-select-sm" style="width: auto;" aria-label="Filter by semester" data-auto-submit-form>
            <option value="">All Semesters</option>
            <c:forEach items="${semesters}" var="sem">
                <option value="${sem}" ${criteria.semester == sem ? 'selected' : ''}>
                    Sem <c:out value="${sem}" />
                </option>
            </c:forEach>
        </select>

        <select name="type" class="form-select form-select-sm" style="width: auto;" aria-label="Filter by course type" data-auto-submit-form>
            <option value="">All Types</option>
            <c:forEach items="${types}" var="t">
                <option value="${t.name()}" ${criteria.type == t.name() ? 'selected' : ''}>
                    <c:out value="${t.label}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="btn btn-fwms-outline btn-sm">Search</button>
        <c:if test="${criteria.filtered}">
            <a href="${ctx}/subjects" class="btn btn-fwms-outline btn-sm">Reset</a>
        </c:if>
    </form>
</div>

<c:choose>
    <c:when test="${empty result.items}">
        <div class="fwms-card">
            <fwms:emptyState title="${criteria.filtered ? 'No matching subjects found' : 'No subjects in catalog yet'}"
                             message="${criteria.filtered ? 'Try resetting your search or switching department tabs.' : 'Add courses to start assigning teaching hours.'}"
                             iconName="book"
                             resetLabel="Reset Filters"
                             resetUrl="${criteria.filtered ? ctx.concat('/subjects') : ''}"
                             actionLabel="Add Subject"
                             actionUrl="${ctx}/subjects/new" />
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
                                     baseUrl="${ctx}/subjects"
                                     querySuffix="${paginationQuerySuffix}" />
                </jsp:attribute>
                <jsp:body>
                    <table class="table fwms-table align-middle">
                        <thead>
                            <tr>
                                <th scope="col">
                                    <a href="${ctx}/subjects?sortBy=subjectCode&amp;sortDir=${criteria.sortBy == 'subjectCode' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'subjectCode' ? 'active' : ''}">
                                        <span>Subject</span>
                                        <fwms:icon name="${criteria.sortBy == 'subjectCode' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/subjects?sortBy=department&amp;sortDir=${criteria.sortBy == 'department' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'department' ? 'active' : ''}">
                                        <span>Dept</span>
                                        <fwms:icon name="${criteria.sortBy == 'department' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/subjects?sortBy=totalHours&amp;sortDir=${criteria.sortBy == 'totalHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'totalHours' ? 'active' : ''}">
                                        <span>Hours (L-T-P)</span>
                                        <fwms:icon name="${criteria.sortBy == 'totalHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/subjects?sortBy=allocated&amp;sortDir=${criteria.sortBy == 'allocated' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'allocated' ? 'active' : ''}">
                                        <span>Assignment Status</span>
                                        <fwms:icon name="${criteria.sortBy == 'allocated' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col" class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${result.items}" var="item">
                                <tr>
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <span class="fwms-badge-code"><c:out value="${item.subjectCode}" /></span>
                                            <a href="${ctx}/subjects/${item.id}/edit" class="fw-semibold text-body">
                                                <c:out value="${item.subjectName}" />
                                            </a>
                                        </div>
                                        <div class="small text-muted mt-1">
                                            Sem <c:out value="${item.semester}" /> &middot;
                                            <c:out value="${item.type.label}" /> &middot;
                                            <c:out value="${item.credits}" /> Credit<c:if test="${item.credits != 1}">s</c:if>
                                        </div>
                                    </td>
                                    <td>
                                        <a href="${ctx}/departments/${item.departmentId}" class="fwms-dept-pill text-decoration-none">
                                            <c:out value="${item.departmentCode}" />
                                        </a>
                                    </td>
                                    <td class="font-mono-num text-nowrap">
                                        <strong><c:out value="${item.totalWeeklyHours}" /> hrs</strong>
                                        <span class="small text-muted">(<c:out value="${item.ltpDisplay}" />)</span>
                                    </td>
                                    <td>
                                        <fwms:statusBadge status="${item.allocated ? 'ALLOCATED' : 'UNALLOCATED'}" />
                                        <c:if test="${item.allocated && not empty item.holdersSummary}">
                                            <div class="small text-muted mt-1" style="max-width: 240px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;"
                                                 title="${fn:escapeXml(item.holdersSummary)}">
                                                <c:out value="${item.holdersSummary}" />
                                            </div>
                                        </c:if>
                                    </td>
                                    <td class="text-end">
                                        <div class="d-inline-flex align-items-center gap-1">
                                            <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;subjectId=${item.id}"
                                               class="btn btn-fwms-outline btn-sm py-1 px-2">
                                                Assign
                                            </a>
                                            <a href="${ctx}/subjects/${item.id}/edit"
                                               class="fwms-icon-btn"
                                               title="Edit ${fn:escapeXml(item.subjectCode)}"
                                               aria-label="Edit subject ${fn:escapeXml(item.subjectName)}">
                                                <fwms:icon name="edit" size="16" />
                                            </a>
                                            <button type="button"
                                                    class="fwms-icon-btn fwms-icon-btn-danger"
                                                    title="Delete ${fn:escapeXml(item.subjectCode)}"
                                                    aria-label="Delete subject ${fn:escapeXml(item.subjectName)}"
                                                    data-confirm-trigger="true"
                                                    data-confirm-variant="danger"
                                                    data-confirm-title="Delete ${fn:escapeXml(item.subjectCode)}?"
                                                    data-confirm-message="Permanently remove ${fn:escapeXml(item.subjectName)}?"
                                                    data-confirm-warning="${item.deletable ? '' : 'Cannot delete — currently held by: '.concat(fn:escapeXml(item.holdersSummary))}"
                                                    data-confirm-btn-text="Delete"
                                                    data-confirm-action="${ctx}/subjects/${item.id}/delete">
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

        <%-- Mobile Cards --%>
        <div class="d-md-none d-flex flex-column gap-3">
            <c:forEach items="${result.items}" var="item">
                <article class="fwms-mobile-card">
                    <div class="d-flex align-items-center justify-content-between gap-2 mb-2">
                        <span class="fwms-badge-code"><c:out value="${item.subjectCode}" /></span>
                        <fwms:statusBadge status="${item.allocated ? 'ALLOCATED' : 'UNALLOCATED'}" />
                    </div>
                    <h2 class="h6 fw-bold mb-1">
                        <a href="${ctx}/subjects/${item.id}/edit" class="text-body">
                            <c:out value="${item.subjectName}" />
                        </a>
                    </h2>
                    <div class="d-flex flex-wrap align-items-center gap-2 small text-muted mb-2">
                        <span class="fwms-dept-pill"><c:out value="${item.departmentCode}" /></span>
                        <span>Sem <c:out value="${item.semester}" /></span>
                        <span>&middot;</span>
                        <span class="font-mono-num"><c:out value="${item.totalWeeklyHours}" /> hrs (<c:out value="${item.ltpDisplay}" />)</span>
                    </div>
                    <div class="d-flex justify-content-end gap-2">
                        <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;subjectId=${item.id}"
                           class="btn btn-fwms-outline btn-sm">Assign</a>
                        <a href="${ctx}/subjects/${item.id}/edit"
                           class="fwms-icon-btn fwms-touch-target"
                           aria-label="Edit subject ${fn:escapeXml(item.subjectName)}">
                            <fwms:icon name="edit" size="18" />
                        </a>
                    </div>
                </article>
            </c:forEach>

            <div class="fwms-card">
                <fwms:pagination currentPage="${result.page}"
                                 totalPages="${result.totalPages}"
                                 totalItems="${result.totalItems}"
                                 pageSize="${result.size}"
                                 baseUrl="${ctx}/subjects"
                                 querySuffix="${paginationQuerySuffix}" />
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="../layout/footer.jspf" %>
