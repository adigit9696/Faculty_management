<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <div class="d-flex flex-wrap align-items-center gap-2">
            <h1 class="fwms-page-title"><c:out value="${faculty.fullName}" /></h1>
            <span class="fwms-badge-code"><c:out value="${faculty.employeeCode}" /></span>
            <fwms:statusBadge status="${faculty.status.name()}" />
        </div>
        <div class="small text-muted mt-1">
            <c:out value="${faculty.designation}" /> &middot;
            <a href="${ctx}/departments/${faculty.departmentId}"><c:out value="${faculty.departmentName}" /></a>
        </div>
    </div>

    <div class="d-flex flex-wrap align-items-center gap-2">
        <button type="button"
                class="btn btn-fwms-outline"
                data-move-dept-trigger="true"
                data-move-dept-action="${ctx}/faculty/${faculty.id}/assign-department"
                data-move-dept-teacher="${fn:escapeXml(faculty.fullName)}"
                data-move-dept-current="${faculty.departmentId}"
                data-move-dept-redirect="detail">
            Move Department
        </button>
        <a href="${ctx}/faculty/${faculty.id}/edit" class="btn btn-fwms-outline">
            <fwms:icon name="edit" size="16" />
            <span>Edit</span>
        </a>
        <c:if test="${faculty.status.name() == 'ACTIVE'}">
            <a href="${ctx}/allocations/assign?academicYear=${fn:escapeXml(selectedYear)}&amp;departmentId=${faculty.departmentId}&amp;facultyId=${faculty.id}"
               class="btn btn-fwms-primary">
                <fwms:icon name="plus" size="16" />
                <span>Assign Subjects</span>
            </a>
        </c:if>
    </div>
</div>

<c:if test="${not empty blockingErrorBanner}">
    <div class="fwms-error-summary alert-dismissible fade show d-flex align-items-start justify-content-between gap-3" role="alert">
        <div class="d-flex align-items-start gap-2">
            <fwms:icon name="alert-triangle" size="18" cssClass="mt-1 flex-shrink-0" />
            <div class="small"><c:out value="${blockingErrorBanner}" /></div>
        </div>
        <button type="button" class="btn-close flex-shrink-0" data-bs-dismiss="alert" aria-label="Dismiss error"></button>
    </div>
</c:if>

<div class="row g-4 mb-4">
    <div class="col-12 col-lg-5">
        <div class="fwms-card h-100">
            <div class="fwms-card-header">
                <h2 class="h6 fw-bold mb-0">Teacher Details</h2>
                <button type="button"
                        class="fwms-icon-btn fwms-icon-btn-danger"
                        title="Delete teacher"
                        aria-label="Delete ${fn:escapeXml(faculty.fullName)}"
                        data-confirm-trigger="true"
                        data-confirm-variant="danger"
                        data-confirm-title="Delete ${fn:escapeXml(faculty.fullName)}?"
                        data-confirm-message="Permanently remove ${fn:escapeXml(faculty.fullName)}?"
                        data-confirm-warning="${faculty.deletable ? '' : 'Cannot delete: '.concat(faculty.allocationCount).concat(' subject(s) are assigned.')}"
                        data-confirm-btn-text="Delete"
                        data-confirm-action="${ctx}/faculty/${faculty.id}/delete?redirectTo=detail">
                    <fwms:icon name="trash" size="15" />
                </button>
            </div>
            <div class="fwms-card-body">
                <dl class="fwms-profile-list">
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Department</dt>
                        <dd class="fwms-profile-value mb-0">
                            <a href="${ctx}/departments/${faculty.departmentId}"><c:out value="${faculty.departmentName}" /></a>
                        </dd>
                    </div>
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Designation</dt>
                        <dd class="fwms-profile-value mb-0"><c:out value="${faculty.designation}" /></dd>
                    </div>
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Email</dt>
                        <dd class="fwms-profile-value mb-0">
                            <a href="mailto:${fn:escapeXml(faculty.email)}"><c:out value="${faculty.email}" /></a>
                        </dd>
                    </div>
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Phone</dt>
                        <dd class="fwms-profile-value mb-0 font-mono-num">
                            <c:out value="${empty faculty.phone ? '—' : faculty.phone}" />
                        </dd>
                    </div>
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Qualification</dt>
                        <dd class="fwms-profile-value mb-0">
                            <c:out value="${empty faculty.qualification ? '—' : faculty.qualification}" />
                        </dd>
                    </div>
                    <div class="fwms-profile-row">
                        <dt class="fwms-profile-label fw-normal">Joining Date</dt>
                        <dd class="fwms-profile-value mb-0 font-mono-num">
                            <c:out value="${faculty.formattedJoiningDate}" />
                        </dd>
                    </div>
                </dl>
            </div>
        </div>
    </div>

    <div class="col-12 col-lg-7">
        <div class="fwms-card h-100">
            <div class="fwms-card-header">
                <h2 class="h6 fw-bold mb-0">Weekly Workload</h2>
                <form method="get" action="${ctx}/faculty/${faculty.id}" class="d-flex align-items-center gap-2">
                    <label for="detailAcademicYear" class="visually-hidden">Academic Year</label>
                    <select id="detailAcademicYear"
                            name="academicYear"
                            class="form-select form-select-sm font-mono-num"
                            data-auto-submit-form>
                        <c:forEach items="${academicYears}" var="yr">
                            <option value="${fn:escapeXml(yr)}" ${selectedYear == yr ? 'selected' : ''}>
                                AY <c:out value="${yr}" />
                            </option>
                        </c:forEach>
                    </select>
                </form>
            </div>
            <div class="fwms-card-body">
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                    <div>
                        <span class="font-mono-num fw-bold" style="font-size: 1.75rem;">
                            <c:out value="${workload.assignedHours}" /> / <c:out value="${workload.maxWeeklyHours}" /> hrs
                        </span>
                        <span class="font-mono-num fw-semibold ms-2"
                              style="color: ${workload.workloadStatus.name() == 'OVERLOADED' ? 'var(--status-over-text)' : (workload.workloadStatus.name() == 'OPTIMAL' ? 'var(--status-optimal-text)' : 'var(--status-under-text)')};">
                            <fmt:formatNumber value="${workload.utilizationPct}" maxFractionDigits="1" minFractionDigits="1" />%
                        </span>
                    </div>
                    <fwms:statusBadge status="${workload.workloadStatus.name()}" />
                </div>

                <c:set var="barW" value="${workload.utilizationPct > 100 ? 100 : (workload.utilizationPct < 0 ? 0 : workload.utilizationPct)}" />
                <c:set var="fillCls" value="${workload.workloadStatus.name() == 'OVERLOADED' ? 'over' : (workload.workloadStatus.name() == 'OPTIMAL' ? 'optimal' : 'under')}" />
                <div class="fwms-progress-track mb-4" style="height: 10px;"
                     role="progressbar"
                     aria-valuenow="${workload.utilizationPct}"
                     aria-valuemin="0"
                     aria-valuemax="100"
                     aria-label="Teaching workload ${workload.utilizationPct}%">
                    <div class="fwms-progress-fill ${fillCls}" style="width: ${barW}%;"></div>
                </div>

                <div class="fwms-stat-strip">
                    <div class="fwms-stat-item">
                        <div class="small text-muted">Lecture</div>
                        <div class="fw-bold font-mono-num"><c:out value="${workload.lectureHours}" /> hrs</div>
                    </div>
                    <div class="fwms-stat-item">
                        <div class="small text-muted">Tutorial</div>
                        <div class="fw-bold font-mono-num"><c:out value="${workload.tutorialHours}" /> hrs</div>
                    </div>
                    <div class="fwms-stat-item">
                        <div class="small text-muted">Practical</div>
                        <div class="fw-bold font-mono-num"><c:out value="${workload.practicalHours}" /> hrs</div>
                    </div>
                    <div class="fwms-stat-item"
                         style="background-color: ${workload.remainingHours < 0 ? 'var(--status-over-bg)' : 'var(--color-accent-soft)'};">
                        <div class="small" style="color: ${workload.remainingHours < 0 ? 'var(--status-over-text)' : 'var(--color-accent)'};">
                            <c:out value="${workload.remainingHours < 0 ? 'Over Limit' : 'Remaining'}" />
                        </div>
                        <div class="fw-bold font-mono-num"
                             style="color: ${workload.remainingHours < 0 ? 'var(--status-over-text)' : 'var(--color-text)'};">
                            <c:choose>
                                <c:when test="${workload.remainingHours < 0}">+<c:out value="${-workload.remainingHours}" /> hrs</c:when>
                                <c:otherwise><c:out value="${workload.remainingHours}" /> hrs</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="fwms-card overflow-hidden">
    <div class="fwms-card-header">
        <h2 class="h6 fw-bold mb-0">Assigned Subjects (AY <c:out value="${selectedYear}" />)</h2>
        <span class="small text-muted font-mono-num">
            <strong><c:out value="${workload.subjectsCount}" /></strong> subject<c:if test="${workload.subjectsCount != 1}">s</c:if>
            &middot; <strong><c:out value="${workload.assignedHours}" /></strong> hrs/wk
        </span>
    </div>

    <c:choose>
        <c:when test="${empty allocatedSubjects}">
            <fwms:emptyState title="No subjects assigned for ${selectedYear}"
                             message="Assign courses to build this teacher's weekly schedule."
                             iconName="git-branch"
                             actionLabel="Assign Subjects"
                             actionUrl="${ctx}/allocations/assign?academicYear=${selectedYear}&amp;departmentId=${faculty.departmentId}&amp;facultyId=${faculty.id}" />
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table fwms-table align-middle">
                    <thead>
                        <tr>
                            <th scope="col">Code</th>
                            <th scope="col">Subject</th>
                            <th scope="col">Section</th>
                            <th scope="col">Semester</th>
                            <th scope="col">L-T-P</th>
                            <th scope="col">Hours</th>
                            <th scope="col" class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${allocatedSubjects}" var="alloc">
                            <tr>
                                <td><span class="fwms-badge-code"><c:out value="${alloc.subjectCode}" /></span></td>
                                <td class="fw-semibold"><c:out value="${alloc.subjectName}" /></td>
                                <td><span class="fwms-section-pill">Sec <c:out value="${alloc.section}" /></span></td>
                                <td class="text-nowrap">Sem <c:out value="${alloc.semester}" /></td>
                                <td class="font-mono-num text-nowrap"><c:out value="${alloc.ltpDisplay}" /></td>
                                <td class="font-mono-num fw-bold text-nowrap"><c:out value="${alloc.totalHours}" /> hrs</td>
                                <td class="text-end">
                                    <div class="d-inline-flex align-items-center gap-1">
                                        <button type="button"
                                                class="fwms-icon-btn"
                                                title="Reassign subject"
                                                aria-label="Reassign ${fn:escapeXml(alloc.subjectCode)} Section ${fn:escapeXml(alloc.section)}"
                                                data-reassign-trigger="true"
                                                data-reassign-action="${ctx}/allocations/${alloc.allocationId}/reassign"
                                                data-reassign-subject="${fn:escapeXml(alloc.subjectCode)} — ${fn:escapeXml(alloc.subjectName)} (Sec ${fn:escapeXml(alloc.section)}, ${alloc.totalHours} hrs/wk)"
                                                data-reassign-holder="${fn:escapeXml(faculty.fullName)} (${fn:escapeXml(faculty.employeeCode)})"
                                                data-reassign-current-faculty-id="${faculty.id}"
                                                data-reassign-redirect="faculty"
                                                data-reassign-source-faculty="${faculty.id}">
                                            <fwms:icon name="repeat" size="15" />
                                        </button>
                                        <button type="button"
                                                class="fwms-icon-btn fwms-icon-btn-danger"
                                                title="Remove allocation"
                                                aria-label="Remove ${fn:escapeXml(alloc.subjectCode)} Section ${fn:escapeXml(alloc.section)}"
                                                data-confirm-trigger="true"
                                                data-confirm-variant="danger"
                                                data-confirm-title="Remove Subject?"
                                                data-confirm-message="Remove ${fn:escapeXml(alloc.subjectCode)} (Sec ${fn:escapeXml(alloc.section)}, ${alloc.totalHours} hrs/wk) from ${fn:escapeXml(faculty.fullName)}?"
                                                data-confirm-btn-text="Remove"
                                                data-confirm-action="${ctx}/allocations/${alloc.allocationId}/delete?redirectTo=faculty&amp;facultyId=${faculty.id}">
                                            <fwms:icon name="trash" size="15" />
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

<fwms:reassignModal candidates="${reassignCandidates}" />
<fwms:moveDeptModal departments="${departments}" />

<%@ include file="../layout/footer.jspf" %>
