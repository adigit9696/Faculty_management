<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%@ include file="../layout/header.jspf" %>

<div class="fwms-page-header">
    <div>
        <h1 class="fwms-page-title">
            <c:out value="${departmentForm.editMode ? 'Edit Department' : 'Add Department'}" />
        </h1>
    </div>
    <a href="${ctx}/departments" class="btn btn-fwms-outline">
        <fwms:icon name="arrow-left" size="16" />
        <span>Back to Departments</span>
    </a>
</div>

<div class="row">
    <div class="col-12 col-lg-7 col-xl-6">
        <div class="fwms-card">
            <div class="fwms-card-body">
                <c:set var="deptActionUrl"
                       value="${departmentForm.editMode ? ctx.concat('/departments/').concat(departmentForm.id) : ctx.concat('/departments')}" />
                <form:form modelAttribute="departmentForm"
                           method="post"
                           action="${deptActionUrl}"
                           data-prevent-double-submit="true">
                    <form:hidden path="id" />
                    <input type="hidden" name="returnView" value="form" />

                    <%@ include file="_formFields.jspf" %>

                    <div class="d-flex justify-content-end gap-2 pt-2 border-top">
                        <a href="${ctx}/departments" class="btn btn-fwms-outline">Cancel</a>
                        <button type="submit" class="btn btn-fwms-primary" data-loading-text="Saving...">
                            <fwms:icon name="save" size="16" />
                            <span><c:out value="${departmentForm.editMode ? 'Update Department' : 'Save Department'}" /></span>
                        </button>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jspf" %>
