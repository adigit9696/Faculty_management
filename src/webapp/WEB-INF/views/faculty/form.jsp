<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">
            <c:out value="${facultyForm.editMode ? 'Edit Teacher' : 'Add Teacher'}" />
        </h1>
    </div>
    <c:choose>
        <c:when test="${returnTo == 'department' && not empty preselectedDeptId}">
            <a href="${ctx}/departments/${preselectedDeptId}" class="btn btn-fwms-outline">
                <fwms:icon name="arrow-left" size="16" />
                <span>Back to Department</span>
            </a>
        </c:when>
        <c:otherwise>
            <a href="${ctx}/faculty" class="btn btn-fwms-outline">
                <fwms:icon name="arrow-left" size="16" />
                <span>Back to Faculty</span>
            </a>
        </c:otherwise>
    </c:choose>
</div>

<div class="fwms-card">
    <c:set var="formActionUrl"
           value="${facultyForm.editMode ? ctx.concat('/faculty/').concat(facultyForm.id) : ctx.concat('/faculty')}" />
    <form:form modelAttribute="facultyForm"
               method="post"
               action="${formActionUrl}"
               data-prevent-double-submit="true">
        <form:hidden path="id" />
        <c:if test="${not empty returnTo}">
            <input type="hidden" name="returnTo" value="${returnTo}" />
        </c:if>

        <div class="fwms-card-body">
            <spring:hasBindErrors name="facultyForm">
                <div class="fwms-error-summary" role="alert" tabindex="-1" data-error-summary aria-labelledby="faculty-error-summary-title">
                    <div class="d-flex align-items-start gap-2">
                        <fwms:icon name="alert-circle" size="18" cssClass="mt-1 flex-shrink-0" />
                        <div>
                            <h2 id="faculty-error-summary-title" class="h6 fw-bold mb-1">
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

            <%-- Core Details --%>
            <section class="fwms-form-section" aria-labelledby="section-identity-heading">
                <h2 id="section-identity-heading" class="fwms-form-section-title">Teacher &amp; Department</h2>

                <div class="row g-3">
                    <div class="col-12 col-md-6">
                        <label for="fullName" class="form-label">Full Name <span class="text-danger">*</span></label>
                        <form:input path="fullName"
                                    id="fullName"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    placeholder="e.g. Dr. Arvind Kulkarni"
                                    maxlength="120"
                                    required="required" />
                        <form:errors path="fullName" element="div" cssClass="invalid-feedback d-block" />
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

                    <div class="col-12 col-md-6">
                        <label for="designation" class="form-label">Designation <span class="text-danger">*</span></label>
                        <form:select path="designation"
                                     id="designation"
                                     cssClass="form-select"
                                     cssErrorClass="form-select is-invalid"
                                     required="required">
                            <form:option value="" label="-- Select Designation --" />
                            <c:forEach items="${designations}" var="desig">
                                <form:option value="${desig.label}" label="${desig.label}" />
                            </c:forEach>
                        </form:select>
                        <form:errors path="designation" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12 col-md-6">
                        <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
                        <form:input path="email"
                                    type="email"
                                    id="email"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    placeholder="name@fwms.edu"
                                    maxlength="160"
                                    required="required" />
                        <form:errors path="email" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12 col-md-6">
                        <label for="employeeCode" class="form-label">Employee Code <span class="text-danger">*</span></label>
                        <form:input path="employeeCode"
                                    id="employeeCode"
                                    cssClass="form-control fwms-code text-uppercase"
                                    cssErrorClass="form-control fwms-code text-uppercase is-invalid"
                                    placeholder="FAC-CSE-001"
                                    maxlength="20"
                                    required="required" />
                        <form:errors path="employeeCode" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12 col-md-6">
                        <label for="maxWeeklyHours" class="form-label">Max Weekly Hours <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <form:input path="maxWeeklyHours"
                                        type="number"
                                        id="maxWeeklyHours"
                                        min="1"
                                        max="40"
                                        cssClass="form-control font-mono-num"
                                        cssErrorClass="form-control font-mono-num is-invalid"
                                        required="required" />
                            <span class="input-group-text">hrs/wk</span>
                        </div>
                        <form:errors path="maxWeeklyHours" element="div" cssClass="invalid-feedback d-block" />
                    </div>
                </div>
            </section>

            <%-- Optional Profile & Status --%>
            <section class="fwms-form-section" aria-labelledby="section-capacity-heading">
                <h2 id="section-capacity-heading" class="fwms-form-section-title">Additional Details</h2>

                <div class="row g-3 align-items-start">
                    <div class="col-12 col-md-4">
                        <label for="phone" class="form-label">Phone</label>
                        <form:input path="phone"
                                    type="tel"
                                    id="phone"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    placeholder="+91-9810011001"
                                    maxlength="20" />
                        <form:errors path="phone" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12 col-md-4">
                        <label for="qualification" class="form-label">Qualification</label>
                        <form:input path="qualification"
                                    id="qualification"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    placeholder="e.g. Ph.D."
                                    maxlength="120" />
                        <form:errors path="qualification" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12 col-md-4">
                        <label for="joiningDate" class="form-label">Joining Date <span class="text-danger">*</span></label>
                        <form:input path="joiningDate"
                                    type="date"
                                    id="joiningDate"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    max="${maxJoiningDate}"
                                    required="required" />
                        <form:errors path="joiningDate" element="div" cssClass="invalid-feedback d-block" />
                    </div>

                    <div class="col-12">
                        <span id="statusGroupLabel" class="form-label d-block">Status</span>
                        <div class="fwms-segmented-control" role="radiogroup" aria-labelledby="statusGroupLabel">
                            <c:forEach items="${statuses}" var="st">
                                <div class="fwms-segmented-option">
                                    <form:radiobutton path="status" id="status_${st.name()}" value="${st.name()}" />
                                    <label for="status_${st.name()}">
                                        <span class="fwms-seg-dot" aria-hidden="true"></span>
                                        <span><c:out value="${st.name()}" /></span>
                                    </label>
                                </div>
                            </c:forEach>
                        </div>
                        <form:errors path="status" element="div" cssClass="invalid-feedback d-block" />
                    </div>
                </div>
            </section>
        </div>

        <div class="fwms-card-header border-top border-bottom-0 justify-content-end gap-2">
            <a href="${facultyForm.editMode ? ctx.concat('/faculty/').concat(facultyForm.id) : (returnTo == 'department' && not empty preselectedDeptId ? ctx.concat('/departments/').concat(preselectedDeptId) : ctx.concat('/faculty'))}"
               class="btn btn-fwms-outline">Cancel</a>
            <button type="submit" class="btn btn-fwms-primary" data-loading-text="Saving...">
                <fwms:icon name="save" size="16" />
                <span><c:out value="${facultyForm.editMode ? 'Update Teacher' : 'Save Teacher'}" /></span>
            </button>
        </div>
    </form:form>
</div>

<%@ include file="../layout/footer.jspf" %>
