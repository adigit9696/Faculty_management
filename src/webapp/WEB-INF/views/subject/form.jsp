<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">
            <c:out value="${subjectForm.editMode ? 'Edit Subject' : 'Add Subject'}" />
        </h1>
    </div>
    <a href="${ctx}/subjects" class="btn btn-fwms-outline">
        <fwms:icon name="arrow-left" size="16" />
        <span>Back to Subjects</span>
    </a>
</div>

<c:set var="formActionUrl"
       value="${subjectForm.editMode ? ctx.concat('/subjects/').concat(subjectForm.id) : ctx.concat('/subjects')}" />

<form:form modelAttribute="subjectForm"
           method="post"
           action="${formActionUrl}"
           data-subject-hours-form="true"
           data-prevent-double-submit="true">
    <form:hidden path="id" />

    <div class="row g-4 align-items-start">
        <div class="col-12 col-xl-8">
            <div class="fwms-card">
                <div class="fwms-card-body">
                    <spring:hasBindErrors name="subjectForm">
                        <div class="fwms-error-summary" role="alert" tabindex="-1" data-error-summary aria-labelledby="subject-error-summary-title">
                            <div class="d-flex align-items-start gap-2">
                                <fwms:icon name="alert-circle" size="18" cssClass="mt-1 flex-shrink-0" />
                                <div>
                                    <h2 id="subject-error-summary-title" class="h6 fw-bold mb-1">
                                        Please fix <c:out value="${errors.errorCount}" /> error<c:if test="${errors.errorCount > 1}">s</c:if>:
                                    </h2>
                                    <ul class="mb-0 ps-3 small">
                                        <c:forEach items="${errors.fieldErrors}" var="err">
                                            <li>
                                                <a href="#${err.field}"><c:out value="${err.defaultMessage}" /></a>
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </spring:hasBindErrors>

                    <section class="fwms-form-section" aria-labelledby="section-course-id-heading">
                        <h2 id="section-course-id-heading" class="fwms-form-section-title">Course Details</h2>

                        <div class="row g-3">
                            <div class="col-12 col-md-6">
                                <label for="subjectCode" class="form-label">Subject Code <span class="text-danger">*</span></label>
                                <form:input path="subjectCode"
                                            id="subjectCode"
                                            cssClass="form-control fwms-code text-uppercase"
                                            cssErrorClass="form-control fwms-code text-uppercase is-invalid"
                                            placeholder="CS502"
                                            maxlength="20"
                                            required="required" />
                                <form:errors path="subjectCode" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="departmentId" class="form-label">Department <span class="text-danger">*</span></label>
                                <form:select path="departmentId"
                                             id="departmentId"
                                             cssClass="form-select"
                                             cssErrorClass="form-select is-invalid"
                                             required="required">
                                    <form:option value="" label="-- Select Department --" />
                                    <c:forEach items="${departments}" var="dept">
                                        <form:option value="${dept.id}">
                                            <c:out value="${dept.code}" /> &mdash; <c:out value="${dept.name}" />
                                        </form:option>
                                    </c:forEach>
                                </form:select>
                                <form:errors path="departmentId" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12">
                                <label for="subjectName" class="form-label">Subject Name <span class="text-danger">*</span></label>
                                <form:input path="subjectName"
                                            id="subjectName"
                                            cssClass="form-control"
                                            cssErrorClass="form-control is-invalid"
                                            placeholder="e.g. Distributed Systems"
                                            maxlength="150"
                                            required="required" />
                                <form:errors path="subjectName" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="semester" class="form-label">Semester <span class="text-danger">*</span></label>
                                <form:select path="semester"
                                             id="semester"
                                             cssClass="form-select"
                                             cssErrorClass="form-select is-invalid"
                                             required="required">
                                    <c:forEach items="${semesters}" var="sem">
                                        <form:option value="${sem}" label="Semester ${sem}" />
                                    </c:forEach>
                                </form:select>
                                <form:errors path="semester" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="credits" class="form-label">Credits <span class="text-danger">*</span></label>
                                <form:input path="credits"
                                            type="number"
                                            id="credits"
                                            min="1"
                                            max="10"
                                            cssClass="form-control font-mono-num"
                                            cssErrorClass="form-control font-mono-num is-invalid"
                                            required="required" />
                                <form:errors path="credits" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12">
                                <span id="courseTypeLabel" class="form-label d-block">Course Type <span class="text-danger">*</span></span>
                                <div class="fwms-type-grid" role="radiogroup" aria-labelledby="courseTypeLabel">
                                    <c:forEach items="${types}" var="t">
                                        <div class="fwms-type-option">
                                            <form:radiobutton path="type" id="type_${t.name()}" value="${t.name()}" />
                                            <label for="type_${t.name()}" class="fwms-type-card">
                                                <fwms:icon name="${t.iconName}" size="18" />
                                                <span><c:out value="${t.name()}" /></span>
                                            </label>
                                        </div>
                                    </c:forEach>
                                </div>
                                <form:errors path="type" element="div" cssClass="invalid-feedback d-block" />
                            </div>
                        </div>
                    </section>

                    <section class="fwms-form-section" aria-labelledby="section-ltp-heading">
                        <h2 id="section-ltp-heading" class="fwms-form-section-title">Weekly Teaching Hours</h2>

                        <div class="row g-3">
                            <div class="col-12 col-sm-4">
                                <label for="lectureHours" class="form-label">Lecture (L)</label>
                                <form:input path="lectureHours"
                                            type="number"
                                            id="lectureHours"
                                            min="0"
                                            max="20"
                                            cssClass="form-control font-mono-num fw-bold"
                                            cssErrorClass="form-control font-mono-num fw-bold is-invalid"
                                            required="required" />
                                <form:errors path="lectureHours" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12 col-sm-4">
                                <label for="tutorialHours" class="form-label">Tutorial (T)</label>
                                <form:input path="tutorialHours"
                                            type="number"
                                            id="tutorialHours"
                                            min="0"
                                            max="20"
                                            cssClass="form-control font-mono-num fw-bold"
                                            cssErrorClass="form-control font-mono-num fw-bold is-invalid"
                                            required="required" />
                                <form:errors path="tutorialHours" element="div" cssClass="invalid-feedback d-block" />
                            </div>

                            <div class="col-12 col-sm-4">
                                <label for="practicalHours" class="form-label">Practical (P)</label>
                                <form:input path="practicalHours"
                                            type="number"
                                            id="practicalHours"
                                            min="0"
                                            max="20"
                                            cssClass="form-control font-mono-num fw-bold"
                                            cssErrorClass="form-control font-mono-num fw-bold is-invalid"
                                            required="required" />
                                <form:errors path="practicalHours" element="div" cssClass="invalid-feedback d-block" />
                            </div>
                        </div>
                    </section>
                </div>

                <div class="fwms-card-header border-top border-bottom-0 justify-content-end gap-2">
                    <a href="${ctx}/subjects" class="btn btn-fwms-outline">Cancel</a>
                    <button type="submit" class="btn btn-fwms-primary" data-loading-text="Saving...">
                        <fwms:icon name="save" size="16" />
                        <span><c:out value="${subjectForm.editMode ? 'Update Subject' : 'Save Subject'}" /></span>
                    </button>
                </div>
            </div>
        </div>

        <div class="col-12 col-xl-4">
            <aside class="fwms-card fwms-sticky-summary" aria-label="Weekly Hours Summary" aria-live="polite">
                <div class="fwms-card-body">
                    <c:set var="initL" value="${empty subjectForm.lectureHours ? 0 : subjectForm.lectureHours}" />
                    <c:set var="initT" value="${empty subjectForm.tutorialHours ? 0 : subjectForm.tutorialHours}" />
                    <c:set var="initP" value="${empty subjectForm.practicalHours ? 0 : subjectForm.practicalHours}" />
                    <c:set var="initTotal" value="${subjectForm.computedTotalWeeklyHours}" />

                    <div class="small text-muted mb-1">Total Weekly Hours</div>
                    <div class="font-mono-num fw-bold mb-3" style="font-size: 1.75rem; line-height: 1.2;" data-total-hours-display>
                        <c:out value="${initTotal}" /> hrs / week
                    </div>

                    <div class="d-flex justify-content-between align-items-center small mb-2">
                        <span class="text-muted">L-T-P Split</span>
                        <span class="font-mono-num fw-semibold" data-ltp-ratio>
                            <c:out value="${initL}" /> - <c:out value="${initT}" /> - <c:out value="${initP}" />
                        </span>
                    </div>

                    <div class="fwms-ltp-stacked-track mb-3" aria-hidden="true">
                        <div class="fwms-ltp-seg-l" data-l-segment
                             style="width: ${initTotal > 0 ? (initL * 100.0 / initTotal) : 0}%;"></div>
                        <div class="fwms-ltp-seg-t" data-t-segment
                             style="width: ${initTotal > 0 ? (initT * 100.0 / initTotal) : 0}%;"></div>
                        <div class="fwms-ltp-seg-p" data-p-segment
                             style="width: ${initTotal > 0 ? (initP * 100.0 / initTotal) : 0}%;"></div>
                    </div>

                    <div class="fwms-badge ${initTotal > 0 ? 'fwms-badge-optimal' : 'fwms-badge-over'} w-100 justify-content-center py-2"
                         data-hours-validity-badge>
                        <span data-hours-valid-icon class="${initTotal > 0 ? '' : 'd-none'}">
                            <fwms:icon name="check-circle" size="14" />
                        </span>
                        <span data-hours-invalid-icon class="${initTotal > 0 ? 'd-none' : ''}">
                            <fwms:icon name="alert-triangle" size="14" />
                        </span>
                        <span data-hours-validity-text>
                            <c:out value="${initTotal > 0 ? 'Valid weekly hours' : 'Total weekly hours must be > 0'}" />
                        </span>
                    </div>
                </div>
            </aside>
        </div>
    </div>
</form:form>

<%@ include file="../layout/footer.jspf" %>
