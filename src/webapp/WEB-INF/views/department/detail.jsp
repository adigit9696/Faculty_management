<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <div class="d-flex flex-wrap align-items-center gap-2">
            <h1 class="fwms-page-title"><c:out value="${department.name}" /></h1>
            <span class="fwms-badge-code"><c:out value="${department.code}" /></span>
        </div>
        <c:if test="${not empty department.hodName}">
            <div class="small text-muted mt-1">HOD: <c:out value="${department.hodName}" /></div>
        </c:if>
    </div>

    <div class="d-flex flex-wrap align-items-center gap-2">
        <a href="${ctx}/allocations/assign?departmentId=${department.id}" class="btn btn-fwms-outline">
            <fwms:icon name="git-branch" size="16" />
            <span>Assign Subjects</span>
        </a>
        <a href="${ctx}/faculty/new?departmentId=${department.id}&amp;returnTo=department" class="btn btn-fwms-primary">
            <fwms:icon name="plus" size="16" />
            <span>New Teacher in <c:out value="${department.code}" /></span>
        </a>
    </div>
</div>

<%-- Section 1: Department Teachers & One-Click Teacher Transfer --%>
<div class="fwms-card overflow-hidden mb-4">
    <div class="fwms-card-header">
        <h2 class="h6 fw-bold mb-0">
            Department Teachers (<c:out value="${fn:length(departmentTeachers)}" />)
        </h2>

        <c:if test="${not empty otherTeachers}">
            <form method="post" action="${ctx}/departments/${department.id}/assign-teacher"
                  class="d-flex flex-wrap align-items-center gap-2" data-prevent-double-submit="true">
                <label for="transferFacultySelect" class="visually-hidden">Assign existing teacher to this department</label>
                <select id="transferFacultySelect" name="facultyId" class="form-select form-select-sm" style="min-width: 240px;" required="required">
                    <option value="">Assign existing teacher to <c:out value="${department.code}" />...</option>
                    <c:forEach items="${otherTeachers}" var="other">
                        <option value="${other.id}">
                            <c:out value="${other.fullName}" /> (<c:out value="${other.departmentCode}" /> &bull; <c:out value="${other.designation}" />)
                        </option>
                    </c:forEach>
                </select>
                <button type="submit" class="btn btn-fwms-outline btn-sm" data-loading-text="Assigning...">
                    Assign to <c:out value="${department.code}" />
                </button>
            </form>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty departmentTeachers}">
            <fwms:emptyState title="No teachers in ${department.code}"
                             message="Add a new teacher or assign an existing teacher from another department above."
                             iconName="users"
                             actionLabel="New Teacher"
                             actionUrl="${ctx}/faculty/new?departmentId=${department.id}&amp;returnTo=department" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">Teacher</th>
                            <th scope="col">Weekly Load (AY <c:out value="${defaultAcademicYear}" />)</th>
                            <th scope="col">Status</th>
                            <th scope="col" class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${departmentTeachers}" var="fac">
                            <tr>
                                <td>
                                    <a href="${ctx}/faculty/${fac.id}" class="fw-semibold text-body">
                                        <c:out value="${fac.fullName}" />
                                    </a>
                                    <div class="small text-muted">
                                        <span class="font-mono-num"><c:out value="${fac.employeeCode}" /></span>
                                        &middot; <c:out value="${fac.designation}" />
                                    </div>
                                </td>
                                <td>
                                    <div class="d-flex flex-wrap align-items-center gap-3">
                                        <div style="min-width: 170px;">
                                            <fwms:workloadBar assignedHours="${fac.assignedHours}"
                                                              maxHours="${fac.maxWeeklyHours}"
                                                              utilizationPct="${fac.utilizationPct}"
                                                              status="${fac.workloadStatus.name()}" />
                                        </div>
                                        <fwms:statusBadge status="${fac.workloadStatus.name()}" />
                                    </div>
                                </td>
                                <td>
                                    <fwms:statusBadge status="${fac.status.name()}" />
                                </td>
                                <td class="text-end">
                                    <div class="d-inline-flex align-items-center gap-1">
                                        <a href="${ctx}/allocations/assign?departmentId=${department.id}&amp;facultyId=${fac.id}"
                                           class="btn btn-fwms-outline btn-sm py-1 px-2">
                                            Assign Subjects
                                        </a>
                                        <button type="button"
                                                class="btn btn-fwms-outline btn-sm py-1 px-2"
                                                data-move-dept-trigger="true"
                                                data-move-dept-action="${ctx}/faculty/${fac.id}/assign-department"
                                                data-move-dept-teacher="${fn:escapeXml(fac.fullName)}"
                                                data-move-dept-current="${department.id}"
                                                data-move-dept-redirect="department"
                                                data-move-dept-source="${department.id}">
                                            Move Dept
                                        </button>
                                        <a href="${ctx}/faculty/${fac.id}/edit"
                                           class="fwms-icon-btn"
                                           title="Edit ${fn:escapeXml(fac.fullName)}"
                                           aria-label="Edit ${fn:escapeXml(fac.fullName)}">
                                            <fwms:icon name="edit" size="16" />
                                        </a>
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

<%-- Section 2: Department Subjects --%>
<div class="fwms-card overflow-hidden">
    <div class="fwms-card-header">
        <h2 class="h6 fw-bold mb-0">
            Department Subjects (<c:out value="${fn:length(departmentSubjects)}" />)
        </h2>
        <a href="${ctx}/subjects/new" class="small fw-semibold">Add Subject</a>
    </div>

    <c:choose>
        <c:when test="${empty departmentSubjects}">
            <fwms:emptyState title="No subjects in ${department.code}"
                             message="Add courses for this department to start allocating teaching hours."
                             iconName="book"
                             actionLabel="Add Subject"
                             actionUrl="${ctx}/subjects/new" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">Code</th>
                            <th scope="col">Subject</th>
                            <th scope="col">Hours (L-T-P)</th>
                            <th scope="col">Assigned Holders</th>
                            <th scope="col" class="text-end">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${departmentSubjects}" var="subj">
                            <tr>
                                <td>
                                    <span class="fwms-badge-code"><c:out value="${subj.subjectCode}" /></span>
                                </td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${subj.subjectName}" /></div>
                                    <div class="small text-muted">
                                        Sem <c:out value="${subj.semester}" /> &middot; <c:out value="${subj.type.label}" />
                                    </div>
                                </td>
                                <td class="font-mono-num text-nowrap">
                                    <c:out value="${subj.ltpDisplay}" />
                                    <span class="text-muted mx-1">/</span>
                                    <strong><c:out value="${subj.totalWeeklyHours}" /> hrs</strong>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${subj.allocated}">
                                            <span class="small"><c:out value="${subj.holdersSummary}" /></span>
                                        </c:when>
                                        <c:otherwise>
                                            <fwms:statusBadge status="UNALLOCATED" />
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <a href="${ctx}/allocations/assign?departmentId=${department.id}&amp;subjectId=${subj.id}"
                                       class="btn btn-fwms-outline btn-sm py-1 px-2">
                                        Assign
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<fwms:moveDeptModal departments="${allDepartments}" />

<%@ include file="../layout/footer.jspf" %>
