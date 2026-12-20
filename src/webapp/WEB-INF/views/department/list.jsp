<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Departments</h1>
    </div>
    <div class="d-flex align-items-center gap-2">
        <button type="button"
                class="btn btn-fwms-primary"
                data-dept-modal-trigger="true"
                data-dept-mode="create"
                data-dept-action="${ctx}/departments">
            <fwms:icon name="plus" size="16" />
            <span>Add Department</span>
        </button>
    </div>
</div>

<div class="fwms-card overflow-hidden">
    <div class="fwms-card-header">
        <span class="small text-muted">
            Showing <strong class="text-body tabular-nums"><c:out value="${departments.size()}" /></strong> department<c:if test="${departments.size() != 1}">s</c:if>
        </span>
        <form method="get" action="${ctx}/departments" class="d-flex align-items-center gap-2 flex-wrap">
            <input type="hidden" name="sortBy" value="${fn:escapeXml(sortBy)}" />
            <input type="hidden" name="sortDir" value="${fn:escapeXml(sortDir)}" />
            <div class="fwms-search-group">
                <span class="fwms-search-icon">
                    <fwms:icon name="search" size="15" />
                </span>
                <input type="search"
                       name="keyword"
                       value="<c:out value='${keyword}' />"
                       class="form-control form-control-sm"
                       style="min-width: 220px;"
                       aria-label="Search departments"
                       placeholder="Search code, name, or HOD..." />
            </div>
            <button type="submit" class="btn btn-fwms-outline btn-sm">Search</button>
            <c:if test="${not empty keyword}">
                <a href="${ctx}/departments" class="btn btn-fwms-outline btn-sm">Reset</a>
            </c:if>
        </form>
    </div>

    <c:choose>
        <c:when test="${empty departments}">
            <fwms:emptyState title="No departments found"
                             message="Try clearing your search or add a new academic department."
                             iconName="building"
                             resetLabel="Show All Departments"
                             resetUrl="${not empty keyword ? ctx.concat('/departments') : ''}" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">
                                <c:url var="sortCodeUrl" value="/departments">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:param name="sortBy" value="code" />
                                    <c:param name="sortDir" value="${sortBy == 'code' && sortDir == 'asc' ? 'desc' : 'asc'}" />
                                </c:url>
                                <a href="${sortCodeUrl}" class="fwms-sort-link ${sortBy == 'code' ? 'active' : ''}">
                                    <span>Code</span>
                                    <fwms:icon name="${sortBy == 'code' ? (sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <c:url var="sortNameUrl" value="/departments">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:param name="sortBy" value="name" />
                                    <c:param name="sortDir" value="${sortBy == 'name' && sortDir == 'asc' ? 'desc' : 'asc'}" />
                                </c:url>
                                <a href="${sortNameUrl}" class="fwms-sort-link ${sortBy == 'name' ? 'active' : ''}">
                                    <span>Department</span>
                                    <fwms:icon name="${sortBy == 'name' ? (sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col">
                                <c:url var="sortHodUrl" value="/departments">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:param name="sortBy" value="hodName" />
                                    <c:param name="sortDir" value="${sortBy == 'hodName' && sortDir == 'asc' ? 'desc' : 'asc'}" />
                                </c:url>
                                <a href="${sortHodUrl}" class="fwms-sort-link ${sortBy == 'hodName' ? 'active' : ''}">
                                    <span>Head of Department</span>
                                    <fwms:icon name="${sortBy == 'hodName' ? (sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-center">
                                <c:url var="sortFacultyUrl" value="/departments">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:param name="sortBy" value="facultyCount" />
                                    <c:param name="sortDir" value="${sortBy == 'facultyCount' && sortDir == 'asc' ? 'desc' : 'asc'}" />
                                </c:url>
                                <a href="${sortFacultyUrl}" class="fwms-sort-link justify-content-center ${sortBy == 'facultyCount' ? 'active' : ''}">
                                    <span>Teachers</span>
                                    <fwms:icon name="${sortBy == 'facultyCount' ? (sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-center">
                                <c:url var="sortSubjUrl" value="/departments">
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}" /></c:if>
                                    <c:param name="sortBy" value="subjectCount" />
                                    <c:param name="sortDir" value="${sortBy == 'subjectCount' && sortDir == 'asc' ? 'desc' : 'asc'}" />
                                </c:url>
                                <a href="${sortSubjUrl}" class="fwms-sort-link justify-content-center ${sortBy == 'subjectCount' ? 'active' : ''}">
                                    <span>Subjects</span>
                                    <fwms:icon name="${sortBy == 'subjectCount' ? (sortDir == 'asc' ? 'arrow-up' : 'arrow-down') : 'chevrons-up-down'}" size="13" />
                                </a>
                            </th>
                            <th scope="col" class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${departments}" var="dept">
                            <tr>
                                <td>
                                    <a href="${ctx}/departments/${dept.id}" class="fwms-badge-code text-decoration-none">
                                        <c:out value="${dept.code}" />
                                    </a>
                                </td>
                                <td>
                                    <a href="${ctx}/departments/${dept.id}" class="fw-semibold text-body">
                                        <c:out value="${dept.name}" />
                                    </a>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty dept.hodName}">
                                            <c:out value="${dept.hodName}" />
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">&mdash;</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-center">
                                    <a href="${ctx}/departments/${dept.id}"
                                       class="fwms-count-pill fwms-count-pill-accent"
                                       title="Manage teachers in ${dept.code}">
                                        <c:out value="${dept.facultyCount}" />
                                    </a>
                                </td>
                                <td class="text-center">
                                    <a href="${ctx}/subjects?departmentId=${dept.id}"
                                       class="fwms-count-pill fwms-count-pill-optimal"
                                       title="View subjects in ${dept.code}">
                                        <c:out value="${dept.subjectCount}" />
                                    </a>
                                </td>
                                <td class="text-end">
                                    <div class="d-inline-flex align-items-center gap-1">
                                        <a href="${ctx}/departments/${dept.id}"
                                           class="btn btn-fwms-outline btn-sm py-1 px-2">
                                            Manage Roster
                                        </a>
                                        <button type="button"
                                                class="fwms-icon-btn fwms-touch-target"
                                                title="Edit ${dept.code}"
                                                aria-label="Edit department ${fn:escapeXml(dept.name)}"
                                                data-dept-modal-trigger="true"
                                                data-dept-mode="edit"
                                                data-dept-action="${ctx}/departments/${dept.id}"
                                                data-dept-code="${fn:escapeXml(dept.code)}"
                                                data-dept-name="${fn:escapeXml(dept.name)}"
                                                data-dept-hod="${fn:escapeXml(empty dept.hodName ? '' : dept.hodName)}">
                                            <fwms:icon name="edit" size="16" />
                                        </button>
                                        <button type="button"
                                                class="fwms-icon-btn fwms-icon-btn-danger fwms-touch-target"
                                                title="Delete ${fn:escapeXml(dept.code)}"
                                                aria-label="Delete department ${fn:escapeXml(dept.name)}"
                                                data-confirm-trigger="true"
                                                data-confirm-variant="danger"
                                                data-confirm-title="Delete Department ${fn:escapeXml(dept.code)}?"
                                                data-confirm-message="Permanently remove ${fn:escapeXml(dept.name)}?"
                                                data-confirm-warning="${dept.deletable ? '' : 'Cannot delete: '.concat(dept.facultyCount).concat(' teacher(s) and ').concat(dept.subjectCount).concat(' subject(s) belong to this department.')}"
                                                data-confirm-btn-text="Delete"
                                                data-confirm-action="${ctx}/departments/${dept.id}/delete">
                                            <fwms:icon name="trash" size="16" />
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%-- Clean Modal for Quick Add / Edit Department --%>
<div class="modal fade" id="fwmsDeptModal" tabindex="-1" aria-labelledby="fwmsDeptModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h2 class="modal-title h6 fw-bold mb-0" id="fwmsDeptModalTitle" data-dept-modal-title>
                    Add Department
                </h2>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close dialog"></button>
            </div>
            <form method="post" action="${ctx}/departments" data-dept-modal-form data-prevent-double-submit>
                <input type="hidden" name="returnView" value="form" />
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="modalDeptCode" class="form-label">Department Code <span class="text-danger">*</span></label>
                        <input type="text"
                               id="modalDeptCode"
                               name="code"
                               class="form-control fwms-code text-uppercase"
                               placeholder="e.g. CSE"
                               maxlength="16"
                               required="required" />
                    </div>
                    <div class="mb-3">
                        <label for="modalDeptName" class="form-label">Department Name <span class="text-danger">*</span></label>
                        <input type="text"
                               id="modalDeptName"
                               name="name"
                               class="form-control"
                               placeholder="e.g. Computer Science &amp; Engineering"
                               maxlength="120"
                               required="required" />
                    </div>
                    <div>
                        <label for="modalDeptHod" class="form-label">Head of Department</label>
                        <input type="text"
                               id="modalDeptHod"
                               name="hodName"
                               class="form-control"
                               placeholder="e.g. Dr. Arvind Kulkarni"
                               maxlength="120" />
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-fwms-outline" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-fwms-primary" data-dept-modal-submit data-loading-text="Saving...">
                        Add Department
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jspf" %>
