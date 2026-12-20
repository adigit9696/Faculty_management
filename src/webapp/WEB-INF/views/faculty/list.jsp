<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Faculty</h1>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <a href="${ctx}/faculty/new${not empty criteria.departmentId ? '?departmentId='.concat(criteria.departmentId) : ''}" class="btn btn-fwms-primary">
            <fwms:icon name="plus" size="16" />
            <span>Add Teacher</span>
        </a>
    </div>
</div>

<%-- One-Click Department Filter Pills + Compact Search --%>
<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
    <nav class="fwms-filter-pills" aria-label="Filter teachers by department">
        <a href="${ctx}/faculty" class="fwms-filter-pill ${empty criteria.departmentId ? 'active' : ''}">All</a>
        <c:forEach items="${departments}" var="dept">
            <a href="${ctx}/faculty?departmentId=${dept.id}"
               class="fwms-filter-pill ${criteria.departmentId == dept.id ? 'active' : ''}"
               title="${fn:escapeXml(dept.name)}">
                <c:out value="${dept.code}" />
            </a>
        </c:forEach>
    </nav>

    <form method="get" action="${ctx}/faculty" class="d-flex flex-wrap align-items-center gap-2">
        <c:if test="${not empty criteria.departmentId}">
            <input type="hidden" name="departmentId" value="${criteria.departmentId}" />
        </c:if>
        <input type="hidden" name="sortBy" value="<c:out value='${criteria.sortBy}' />" />
        <input type="hidden" name="sortDir" value="<c:out value='${criteria.sortDir}' />" />

        <div class="fwms-search-group">
            <span class="fwms-search-icon">
                <fwms:icon name="search" size="15" />
            </span>
            <input type="search"
                   id="facultyKeyword"
                   name="keyword"
                   value="<c:out value='${criteria.keyword}' />"
                   class="form-control form-control-sm"
                   style="min-width: 220px;"
                   aria-label="Search teacher by name, code, or email"
                   placeholder="Search name or code..." />
        </div>

        <select name="status" class="form-select form-select-sm" style="width: auto;" aria-label="Filter by status" data-auto-submit-form>
            <option value="">All Statuses</option>
            <c:forEach items="${statuses}" var="st">
                <option value="${st.name()}" ${criteria.status == st.name() ? 'selected' : ''}>
                    <c:out value="${st.label}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="btn btn-fwms-outline btn-sm">Search</button>
        <c:if test="${criteria.filtered}">
            <a href="${ctx}/faculty" class="btn btn-fwms-outline btn-sm">Reset</a>
        </c:if>
    </form>
</div>

<c:choose>
    <c:when test="${empty result.items}">
        <div class="fwms-card">
            <fwms:emptyState title="${criteria.filtered ? 'No matching teachers found' : 'No teachers added yet'}"
                             message="${criteria.filtered ? 'Try clearing filters or switching department tabs.' : 'Add teachers and assign them to departments and subjects.'}"
                             iconName="users"
                             resetLabel="Reset Filters"
                             resetUrl="${criteria.filtered ? ctx.concat('/faculty') : ''}"
                             actionLabel="Add Teacher"
                             actionUrl="${ctx}/faculty/new" />
        </div>
    </c:when>
    <c:otherwise>
        <%-- Desktop Data Table --%>
        <div class="d-none d-md-block">
            <fwms:dataTable>
                <jsp:attribute name="footerContent">
                    <fwms:pagination currentPage="${result.page}"
                                     totalPages="${result.totalPages}"
                                     totalItems="${result.totalItems}"
                                     pageSize="${result.size}"
                                     baseUrl="${ctx}/faculty"
                                     querySuffix="${paginationQuerySuffix}" />
                </jsp:attribute>
                <jsp:body>
                    <table class="table fwms-table align-middle">
                        <thead>
                            <tr>
                                <th scope="col">
                                    <a href="${ctx}/faculty?sortBy=fullName&amp;sortDir=${criteria.sortBy == 'fullName' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'fullName' ? 'active' : ''}">
                                        <span>Teacher</span>
                                        <fwms:icon name="${criteria.sortBy == 'fullName' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/faculty?sortBy=department&amp;sortDir=${criteria.sortBy == 'department' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'department' ? 'active' : ''}">
                                        <span>Department</span>
                                        <fwms:icon name="${criteria.sortBy == 'department' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/faculty?sortBy=assignedHours&amp;sortDir=${criteria.sortBy == 'assignedHours' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'assignedHours' ? 'active' : ''}">
                                        <span>Weekly Workload</span>
                                        <fwms:icon name="${criteria.sortBy == 'assignedHours' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col">
                                    <a href="${ctx}/faculty?sortBy=status&amp;sortDir=${criteria.sortBy == 'status' && criteria.sortDir == 'asc' ? 'desc' : 'asc'}${fn:escapeXml(filterQuerySuffix)}"
                                       class="fwms-sort-link ${criteria.sortBy == 'status' ? 'active' : ''}">
                                        <span>Status</span>
                                        <fwms:icon name="${criteria.sortBy == 'status' ? (criteria.sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                    </a>
                                </th>
                                <th scope="col" class="text-end">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${result.items}" var="item">
                                <tr>
                                    <td>
                                        <a href="${ctx}/faculty/${item.id}" class="fw-semibold text-body">
                                            <c:out value="${item.fullName}" />
                                        </a>
                                        <div class="small text-muted">
                                            <span class="font-mono-num"><c:out value="${item.employeeCode}" /></span>
                                            &middot; <c:out value="${item.designation}" />
                                        </div>
                                    </td>
                                    <td>
                                        <div class="d-inline-flex align-items-center gap-2">
                                            <a href="${ctx}/departments/${item.departmentId}"
                                               class="fwms-dept-pill text-decoration-none"
                                               title="Manage ${fn:escapeXml(item.departmentName)} roster">
                                                <c:out value="${item.departmentCode}" />
                                            </a>
                                            <button type="button"
                                                    class="btn btn-link btn-sm p-0 small text-muted"
                                                    title="Move to another department"
                                                    data-move-dept-trigger="true"
                                                    data-move-dept-action="${ctx}/faculty/${item.id}/assign-department"
                                                    data-move-dept-teacher="${fn:escapeXml(item.fullName)}"
                                                    data-move-dept-current="${item.departmentId}"
                                                    data-move-dept-redirect="list">
                                                Move
                                            </button>
                                        </div>
                                    </td>
                                    <td style="min-width: 170px;">
                                        <fwms:workloadBar assignedHours="${item.assignedHours}"
                                                          maxHours="${item.maxWeeklyHours}"
                                                          utilizationPct="${item.utilizationPct}"
                                                          status="${item.workloadStatus.name()}" />
                                    </td>
                                    <td>
                                        <fwms:statusBadge status="${item.status.name()}" />
                                    </td>
                                    <td class="text-end">
                                        <div class="d-inline-flex align-items-center gap-1">
                                            <c:if test="${item.status.name() == 'ACTIVE'}">
                                                <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;facultyId=${item.id}"
                                                   class="btn btn-fwms-outline btn-sm py-1 px-2">
                                                    Assign Subjects
                                                </a>
                                            </c:if>
                                            <a href="${ctx}/faculty/${item.id}/edit"
                                               class="fwms-icon-btn"
                                               title="Edit teacher"
                                               aria-label="Edit ${fn:escapeXml(item.fullName)}">
                                                <fwms:icon name="edit" size="16" />
                                            </a>
                                            <button type="button"
                                                    class="fwms-icon-btn"
                                                    title="${item.status.name() == 'ACTIVE' ? 'Deactivate' : 'Activate'}"
                                                    aria-label="${item.status.name() == 'ACTIVE' ? 'Deactivate ' : 'Activate '}${fn:escapeXml(item.fullName)}"
                                                    data-confirm-trigger="true"
                                                    data-confirm-variant="primary"
                                                    data-confirm-title="${item.status.name() == 'ACTIVE' ? 'Deactivate Teacher?' : 'Reactivate Teacher?'}"
                                                    data-confirm-message="${item.status.name() == 'ACTIVE' ? 'Mark '.concat(fn:escapeXml(item.fullName)).concat(' as Inactive?') : 'Restore '.concat(fn:escapeXml(item.fullName)).concat(' to Active status?')}"
                                                    data-confirm-btn-text="${item.status.name() == 'ACTIVE' ? 'Deactivate' : 'Activate'}"
                                                    data-confirm-action="${ctx}/faculty/${item.id}/toggle-status">
                                                <fwms:icon name="power" size="16" />
                                            </button>
                                            <button type="button"
                                                    class="fwms-icon-btn fwms-icon-btn-danger"
                                                    title="Delete teacher"
                                                    aria-label="Delete ${fn:escapeXml(item.fullName)}"
                                                    data-confirm-trigger="true"
                                                    data-confirm-variant="danger"
                                                    data-confirm-title="Delete ${fn:escapeXml(item.fullName)}?"
                                                    data-confirm-message="Permanently remove ${fn:escapeXml(item.fullName)} (${fn:escapeXml(item.employeeCode)})?"
                                                    data-confirm-warning="${item.deletable ? '' : 'Cannot delete: '.concat(item.allocationCount).concat(' subject(s) are currently assigned. Remove or reassign them first.')}"
                                                    data-confirm-btn-text="Delete"
                                                    data-confirm-action="${ctx}/faculty/${item.id}/delete">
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

        <%-- Mobile Card List --%>
        <div class="d-md-none d-flex flex-column gap-3">
            <c:forEach items="${result.items}" var="item">
                <article class="fwms-mobile-card">
                    <div class="d-flex align-items-center justify-content-between gap-2 mb-2">
                        <a href="${ctx}/departments/${item.departmentId}" class="fwms-dept-pill text-decoration-none">
                            <c:out value="${item.departmentCode}" />
                        </a>
                        <fwms:statusBadge status="${item.status.name()}" />
                    </div>
                    <h2 class="h6 fw-bold mb-1">
                        <a href="${ctx}/faculty/${item.id}" class="text-body">
                            <c:out value="${item.fullName}" />
                        </a>
                    </h2>
                    <div class="small text-muted mb-2">
                        <span class="font-mono-num"><c:out value="${item.employeeCode}" /></span>
                        &middot; <c:out value="${item.designation}" />
                    </div>
                    <div class="mb-3">
                        <fwms:workloadBar assignedHours="${item.assignedHours}"
                                          maxHours="${item.maxWeeklyHours}"
                                          utilizationPct="${item.utilizationPct}"
                                          status="${item.workloadStatus.name()}" />
                    </div>
                    <div class="d-flex flex-wrap justify-content-end gap-2">
                        <c:if test="${item.status.name() == 'ACTIVE'}">
                            <a href="${ctx}/allocations/assign?departmentId=${item.departmentId}&amp;facultyId=${item.id}"
                               class="btn btn-fwms-outline btn-sm">Assign Subjects</a>
                        </c:if>
                        <button type="button"
                                class="btn btn-fwms-outline btn-sm"
                                data-move-dept-trigger="true"
                                data-move-dept-action="${ctx}/faculty/${item.id}/assign-department"
                                data-move-dept-teacher="${fn:escapeXml(item.fullName)}"
                                data-move-dept-current="${item.departmentId}"
                                data-move-dept-redirect="list">
                            Move Dept
                        </button>
                        <a href="${ctx}/faculty/${item.id}/edit" class="fwms-icon-btn fwms-touch-target" aria-label="Edit ${fn:escapeXml(item.fullName)}">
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
                                 baseUrl="${ctx}/faculty"
                                 querySuffix="${paginationQuerySuffix}" />
            </div>
        </div>
    </c:otherwise>
</c:choose>

<fwms:moveDeptModal departments="${departments}" />

<%@ include file="../layout/footer.jspf" %>
