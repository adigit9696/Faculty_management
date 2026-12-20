<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<%-- Clean Header + Segmented View Tabs (Stitch 09-allocation-workspace) --%>
<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">Assign Subjects</h1>
    </div>

    <div class="d-flex flex-wrap align-items-center gap-3">
        <div class="fwms-view-tabs" role="tablist" aria-label="Allocation Views">
            <a href="${ctx}/allocations/assign" class="fwms-view-tab active" aria-current="page">Assign Subjects</a>
            <a href="${ctx}/allocations" class="fwms-view-tab">All Allocations</a>
        </div>
    </div>
</div>

<%-- Department Selector Pills + Academic Year Control --%>
<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
    <nav class="fwms-filter-pills" aria-label="Select Department">
        <c:forEach items="${departments}" var="dept">
            <a href="${ctx}/allocations/assign?academicYear=${fn:escapeXml(allocationForm.academicYear)}&amp;departmentId=${dept.id}&amp;section=${fn:escapeXml(allocationForm.section)}"
               class="fwms-filter-pill ${allocationForm.departmentId == dept.id ? 'active' : ''}"
               title="${fn:escapeXml(dept.name)}">
                <c:out value="${dept.code}" />
            </a>
        </c:forEach>
    </nav>

    <form id="workspaceYearForm" method="get" action="${ctx}/allocations/assign" class="d-flex align-items-center gap-2">
        <input type="hidden" name="departmentId" value="${allocationForm.departmentId}" />
        <input type="hidden" name="facultyId" value="${allocationForm.facultyId}" />
        <input type="hidden" name="section" value="${fn:escapeXml(allocationForm.section)}" />
        <c:if test="${not empty allocationForm.subjectId}">
            <input type="hidden" name="subjectId" value="${allocationForm.subjectId}" />
        </c:if>
        <label for="workspaceAcademicYear" class="small text-muted text-nowrap mb-0">Academic Year:</label>
        <select id="workspaceAcademicYear"
                name="academicYear"
                class="form-select form-select-sm font-mono-num"
                data-auto-submit-form="#workspaceYearForm">
            <c:forEach items="${academicYears}" var="yr">
                <option value="${fn:escapeXml(yr)}" ${allocationForm.academicYear == yr ? 'selected' : ''}>
                    <c:out value="${yr}" />
                </option>
            </c:forEach>
        </select>
    </form>
</div>

<%-- Optional Context Banner when arriving directly from an Unallocated Subject row --%>
<c:if test="${not empty focusedSubject}">
    <div class="fwms-focus-banner">
        <div class="small">
            <strong>Focused Subject:</strong>
            <span class="fwms-badge-code ms-1"><c:out value="${focusedSubject.subjectCode}" /></span>
            <span class="fw-semibold ms-1"><c:out value="${focusedSubject.subjectName}" /></span>
            <span class="text-muted ms-1 font-mono-num">(<c:out value="${focusedSubject.computedTotalWeeklyHours}" /> hrs/wk)</span>
        </div>
        <a href="${ctx}/allocations/assign?academicYear=${fn:escapeXml(allocationForm.academicYear)}&amp;departmentId=${allocationForm.departmentId}&amp;facultyId=${allocationForm.facultyId}&amp;section=${fn:escapeXml(allocationForm.section)}"
           class="small fw-semibold">Clear highlight</a>
    </div>
</c:if>

<%-- Server Policy / Validation Error Summary --%>
<c:if test="${not empty policyErrorMessage}">
    <div class="fwms-error-summary" role="alert" tabindex="-1" data-error-summary>
        <div class="d-flex align-items-start gap-2">
            <fwms:icon name="alert-triangle" size="18" cssClass="mt-1 flex-shrink-0" />
            <div>
                <div class="fw-bold small mb-1">Cannot Assign Subject</div>
                <div class="small"><c:out value="${policyErrorMessage}" /></div>
            </div>
        </div>
    </div>
</c:if>

<spring:hasBindErrors name="allocationForm">
    <div class="fwms-error-summary" role="alert" tabindex="-1" data-error-summary>
        <ul class="mb-0 ps-3 small">
            <c:forEach items="${errors.fieldErrors}" var="err">
                <li><c:out value="${err.defaultMessage}" /></li>
            </c:forEach>
        </ul>
    </div>
</spring:hasBindErrors>

<%-- Master-Detail Workspace: Teachers Left | Current Schedule + 1-Click Available Subjects Right --%>
<div class="row g-4 align-items-start">
    <%-- Left Panel: Teachers in Selected Department --%>
    <div class="col-12 col-lg-4">
        <div class="fwms-card">
            <div class="fwms-card-header">
                <h2 class="h6 fw-bold mb-0">
                    <c:out value="${empty selectedDepartment ? 'Department' : selectedDepartment.code}" /> Teachers
                </h2>
                <span class="small text-muted font-mono-num">
                    <c:out value="${fn:length(departmentFaculty)}" /> active
                </span>
            </div>

            <div class="fwms-card-body">
                <c:choose>
                    <c:when test="${empty departmentFaculty}">
                        <fwms:emptyState title="No active teachers"
                                         message="Add or activate teachers in ${empty selectedDepartment ? 'this department' : selectedDepartment.code} to assign subjects."
                                         iconName="users"
                                         actionLabel="Manage Department"
                                         actionUrl="${not empty selectedDepartment ? ctx.concat('/departments/').concat(selectedDepartment.id) : ctx.concat('/faculty/new')}" />
                    </c:when>
                    <c:otherwise>
                        <div class="fwms-teacher-list" role="navigation" aria-label="Select teacher to assign subjects">
                            <c:forEach items="${departmentFaculty}" var="fac">
                                <c:set var="isSelected" value="${not empty selectedFaculty && selectedFaculty.facultyId == fac.facultyId}" />
                                <c:set var="barW" value="${fac.utilizationPct > 100 ? 100 : (fac.utilizationPct < 0 ? 0 : fac.utilizationPct)}" />
                                <c:set var="fillCls" value="${fac.workloadStatus.name() == 'OVERLOADED' ? 'over' : (fac.workloadStatus.name() == 'OPTIMAL' ? 'optimal' : 'under')}" />
                                <c:url var="teacherUrl" value="/allocations/assign">
                                    <c:param name="academicYear" value="${allocationForm.academicYear}" />
                                    <c:param name="departmentId" value="${allocationForm.departmentId}" />
                                    <c:param name="facultyId" value="${fac.facultyId}" />
                                    <c:param name="section" value="${allocationForm.section}" />
                                    <c:if test="${not empty allocationForm.subjectId}">
                                        <c:param name="subjectId" value="${allocationForm.subjectId}" />
                                    </c:if>
                                </c:url>
                                <a href="${teacherUrl}" class="fwms-teacher-item ${isSelected ? 'active' : ''}">
                                    <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
                                        <div class="min-w-0">
                                            <div class="fw-semibold text-truncate"><c:out value="${fac.fullName}" /></div>
                                            <div class="small text-muted text-truncate"><c:out value="${fac.designation}" /></div>
                                        </div>
                                        <div class="small font-mono-num text-end flex-shrink-0">
                                            <strong><c:out value="${fac.assignedHours}" /> / <c:out value="${fac.maxWeeklyHours}" /> hrs</strong>
                                            <div style="font-size: 0.72rem; color: ${fac.remainingHours <= 0 ? 'var(--status-over-text)' : 'var(--status-optimal-text)'};">
                                                <c:choose>
                                                    <c:when test="${fac.remainingHours < 0}">Overloaded</c:when>
                                                    <c:when test="${fac.remainingHours == 0}">Full</c:when>
                                                    <c:otherwise><c:out value="${fac.remainingHours}" />h free</c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="fwms-progress-track mt-2" style="height: 6px;">
                                        <div class="fwms-progress-fill ${fillCls}" style="width: ${barW}%;"></div>
                                    </div>
                                </a>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <%-- Right Panel: Selected Teacher Schedule & Available Subjects --%>
    <div class="col-12 col-lg-8">
        <div class="fwms-card">
            <div class="fwms-card-body">
                <c:choose>
                    <c:when test="${empty selectedFaculty}">
                        <fwms:emptyState title="Select a Teacher"
                                         message="Choose a teacher on the left to view their current schedule and assign subjects."
                                         iconName="users" />
                    </c:when>
                    <c:otherwise>
                        <%-- Teacher Load Summary --%>
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
                            <div>
                                <div class="d-flex align-items-center gap-2">
                                    <h2 class="h5 fw-bold mb-0"><c:out value="${selectedFaculty.fullName}" /></h2>
                                    <a href="${ctx}/faculty/${selectedFaculty.facultyId}" class="small">Profile</a>
                                </div>
                                <div class="small text-muted font-mono-num mt-1">
                                    <c:out value="${selectedFaculty.assignedHours}" /> / <c:out value="${selectedFaculty.maxWeeklyHours}" /> hrs assigned
                                    &middot;
                                    <c:choose>
                                        <c:when test="${selectedFaculty.remainingHours >= 0}">
                                            <c:out value="${selectedFaculty.remainingHours}" /> hrs free
                                        </c:when>
                                        <c:otherwise>
                                            +<c:out value="${-selectedFaculty.remainingHours}" /> hrs over cap
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                            <fwms:statusBadge status="${selectedFaculty.workloadStatus.name()}" />
                        </div>

                        <c:set var="selBarW" value="${selectedFaculty.utilizationPct > 100 ? 100 : (selectedFaculty.utilizationPct < 0 ? 0 : selectedFaculty.utilizationPct)}" />
                        <c:set var="selFillCls" value="${selectedFaculty.workloadStatus.name() == 'OVERLOADED' ? 'over' : (selectedFaculty.workloadStatus.name() == 'OPTIMAL' ? 'optimal' : 'under')}" />
                        <div class="fwms-progress-track mb-4" style="height: 8px;">
                            <div class="fwms-progress-fill ${selFillCls}" style="width: ${selBarW}%;"></div>
                        </div>

                        <%-- Current Schedule Chips (Inline Reassign / Remove without leaving page) --%>
                        <div class="mb-4">
                            <div class="small text-uppercase fw-semibold text-muted mb-2" style="letter-spacing: 0.04em;">
                                Current Schedule (<c:out value="${fn:length(selectedFacultyAllocations)}" />)
                            </div>
                            <c:choose>
                                <c:when test="${empty selectedFacultyAllocations}">
                                    <div class="small text-muted">No subjects assigned yet for <c:out value="${allocationForm.academicYear}" />.</div>
                                </c:when>
                                <c:otherwise>
                                    <div class="d-flex flex-wrap gap-2">
                                        <c:forEach items="${selectedFacultyAllocations}" var="alloc">
                                            <div class="fwms-sched-chip">
                                                <span class="font-mono-num fw-semibold">
                                                    <c:out value="${alloc.subjectCode}" />
                                                </span>
                                                <span>Sec <c:out value="${alloc.section}" /></span>
                                                <span class="text-muted">&middot; <c:out value="${alloc.totalHours}" />h</span>
                                                <button type="button"
                                                        class="fwms-sched-action"
                                                        title="Reassign ${fn:escapeXml(alloc.subjectCode)} to another teacher"
                                                        aria-label="Reassign ${fn:escapeXml(alloc.subjectCode)} Section ${fn:escapeXml(alloc.section)}"
                                                        data-reassign-trigger="true"
                                                        data-reassign-action="${ctx}/allocations/${alloc.allocationId}/reassign"
                                                        data-reassign-subject="${fn:escapeXml(alloc.subjectCode)} — ${fn:escapeXml(alloc.subjectName)} (Sec ${fn:escapeXml(alloc.section)}, ${alloc.totalHours} hrs/wk)"
                                                        data-reassign-holder="${fn:escapeXml(selectedFaculty.fullName)} (${fn:escapeXml(selectedFaculty.employeeCode)})"
                                                        data-reassign-current-faculty-id="${selectedFaculty.facultyId}"
                                                        data-reassign-redirect="assign"
                                                        data-reassign-source-faculty="${selectedFaculty.facultyId}"
                                                        data-reassign-department-id="${allocationForm.departmentId}"
                                                        data-reassign-academic-year="${fn:escapeXml(allocationForm.academicYear)}"
                                                        data-reassign-section="${fn:escapeXml(allocationForm.section)}">
                                                    <fwms:icon name="repeat" size="13" />
                                                </button>
                                                <button type="button"
                                                        class="fwms-sched-action fwms-sched-action-danger"
                                                        title="Remove ${fn:escapeXml(alloc.subjectCode)}"
                                                        aria-label="Remove ${fn:escapeXml(alloc.subjectCode)} Section ${fn:escapeXml(alloc.section)}"
                                                        data-confirm-trigger="true"
                                                        data-confirm-variant="danger"
                                                        data-confirm-title="Remove Subject?"
                                                        data-confirm-message="Remove ${fn:escapeXml(alloc.subjectCode)} (Sec ${fn:escapeXml(alloc.section)}, ${alloc.totalHours} hrs/wk) from ${fn:escapeXml(selectedFaculty.fullName)}?"
                                                        data-confirm-btn-text="Remove"
                                                        data-confirm-action="${ctx}/allocations/${alloc.allocationId}/delete?redirectTo=assign&amp;facultyId=${selectedFaculty.facultyId}&amp;departmentId=${allocationForm.departmentId}&amp;academicYear=${fn:escapeXml(allocationForm.academicYear)}&amp;section=${fn:escapeXml(allocationForm.section)}">
                                                    <fwms:icon name="trash" size="13" />
                                                </button>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <%-- Available Department Subjects (1-Click Assign per Subject Row) --%>
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3 pt-2">
                            <h3 class="h6 fw-bold mb-0">Available Department Subjects</h3>
                            <div class="fwms-view-tabs" role="navigation" aria-label="Target Section">
                                <c:forEach items="${sections}" var="sec">
                                    <c:url var="secUrl" value="/allocations/assign">
                                        <c:param name="academicYear" value="${allocationForm.academicYear}" />
                                        <c:param name="departmentId" value="${allocationForm.departmentId}" />
                                        <c:param name="facultyId" value="${selectedFaculty.facultyId}" />
                                        <c:param name="section" value="${sec}" />
                                        <c:if test="${not empty allocationForm.subjectId}">
                                            <c:param name="subjectId" value="${allocationForm.subjectId}" />
                                        </c:if>
                                    </c:url>
                                    <a href="${secUrl}" class="fwms-view-tab ${allocationForm.section == sec ? 'active' : ''}">
                                        Sec <c:out value="${sec}" />
                                    </a>
                                </c:forEach>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${empty availableSubjects}">
                                <fwms:emptyState title="No subjects in department"
                                                 message="Add subjects to this department first."
                                                 iconName="book"
                                                 actionLabel="Add Subject"
                                                 actionUrl="${ctx}/subjects/new" />
                            </c:when>
                            <c:otherwise>
                                <div class="fwms-search-group mb-3">
                                    <span class="fwms-search-icon">
                                        <fwms:icon name="search" size="15" />
                                    </span>
                                    <input type="search"
                                           class="form-control form-control-sm"
                                           placeholder="Search subjects by code or name..."
                                           aria-label="Filter available department subjects"
                                           data-live-filter-input="true"
                                           data-live-filter-target="[data-live-filter-item]" />
                                </div>

                                <div class="fwms-assign-list">
                                    <c:forEach items="${availableSubjects}" var="subj">
                                        <c:set var="isFocused" value="${not empty focusedSubject && allocationForm.subjectId == subj.subjectId}" />
                                        <c:set var="isBlockedByCap" value="${subj.exceedsFacultyCap && blockOverAllocation}" />
                                        <div class="fwms-assign-row ${isFocused ? 'is-focused' : ''}"
                                             data-live-filter-item="true"
                                             data-filter-text="${fn:escapeXml(subj.subjectCode)} ${fn:escapeXml(subj.subjectName)} Sem ${subj.semester}">
                                            <div class="min-w-0">
                                                <div class="d-flex flex-wrap align-items-center gap-2">
                                                    <span class="fwms-badge-code"><c:out value="${subj.subjectCode}" /></span>
                                                    <span class="fw-semibold"><c:out value="${subj.subjectName}" /></span>
                                                </div>
                                                <div class="small mt-1 d-flex flex-wrap align-items-center gap-2">
                                                    <span class="text-muted font-mono-num">
                                                        <c:out value="${subj.ltpDisplay}" /> (<c:out value="${subj.totalWeeklyHours}" /> hrs) &middot; Sem <c:out value="${subj.semester}" />
                                                    </span>
                                                    <c:choose>
                                                        <c:when test="${subj.alreadyTakenInSection}">
                                                            <span class="text-muted">
                                                                &bull; Sec <c:out value="${allocationForm.section}" /> assigned to <c:out value="${subj.existingSectionHolder}" />
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${subj.exceedsFacultyCap}">
                                                            <span class="fw-semibold" style="color: var(--status-over-text);">
                                                                Over cap by <c:out value="${subj.projectedHours - selectedFaculty.maxWeeklyHours}" />h
                                                                (<c:out value="${subj.projectedHours}" />/<c:out value="${selectedFaculty.maxWeeklyHours}" />)
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="fw-semibold" style="color: var(--status-optimal-text);">
                                                                Fits: <c:out value="${subj.projectedHours}" />/<c:out value="${selectedFaculty.maxWeeklyHours}" /> hrs
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>

                                            <div class="flex-shrink-0">
                                                <c:choose>
                                                    <c:when test="${subj.alreadyTakenInSection}">
                                                        <span class="fwms-badge fwms-badge-neutral">Taken (Sec <c:out value="${allocationForm.section}" />)</span>
                                                    </c:when>
                                                    <c:when test="${isBlockedByCap}">
                                                        <button type="button" class="btn btn-fwms-outline btn-sm" disabled="disabled">
                                                            Exceeds Cap
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <form method="post" action="${ctx}/allocations/assign" class="d-inline" data-prevent-double-submit="true">
                                                            <input type="hidden" name="academicYear" value="${fn:escapeXml(allocationForm.academicYear)}" />
                                                            <input type="hidden" name="departmentId" value="${allocationForm.departmentId}" />
                                                            <input type="hidden" name="facultyId" value="${selectedFaculty.facultyId}" />
                                                            <input type="hidden" name="section" value="${fn:escapeXml(allocationForm.section)}" />
                                                            <input type="hidden" name="subjectId" value="${subj.subjectId}" />
                                                            <button type="submit" class="btn btn-fwms-primary btn-sm" data-loading-text="Assigning...">
                                                                Assign
                                                            </button>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>

                                <div class="text-center small text-muted py-4 d-none" data-live-filter-empty>
                                    No matching subjects found.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<fwms:reassignModal candidates="${reassignCandidates}" />

<%@ include file="../layout/footer.jspf" %>
