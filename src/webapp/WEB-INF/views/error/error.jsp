<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<%@ include file="../layout/header.jspf" %>

<div class="fwms-error-card">
    <div class="d-flex align-items-center justify-content-between gap-3 mb-4">
        <span class="d-inline-flex align-items-center justify-content-center rounded-3 ${statusCode == 404 ? 'fwms-badge-under' : 'fwms-badge-over'}"
              style="width: 48px; height: 48px;">
            <fwms:icon name="${statusCode == 404 ? 'file-search' : 'alert-triangle'}" size="24" />
        </span>
        <span class="fwms-badge-code">
            HTTP <c:out value="${empty statusCode ? 500 : statusCode}" /> &bull; <c:out value="${empty errorCode ? 'INTERNAL_ERROR' : errorCode}" />
        </span>
    </div>

    <h1 class="h4 fw-bold mb-2">
        <c:out value="${empty statusCode ? 500 : statusCode}" /> &mdash;
        <c:out value="${empty errorTitle ? 'Unexpected System Error' : errorTitle}" />
    </h1>

    <p class="text-muted mb-4">
        <c:out value="${empty errorMessageText ? 'We encountered an unexpected issue processing your request. No data was modified.' : errorMessageText}" />
    </p>

    <c:if test="${not empty errorRefId}">
        <div class="mb-4">
            <span class="fwms-badge-code">REF: <c:out value="${errorRefId}" /></span>
        </div>
    </c:if>

    <hr class="my-4" style="border-color: var(--color-border-subtle);" />

    <div class="d-flex flex-wrap gap-2">
        <a href="${ctx}/" class="btn btn-fwms-primary">
            <fwms:icon name="dashboard" size="16" />
            <span>Return to Dashboard</span>
        </a>
        <button type="button" class="btn btn-fwms-outline" data-history-back="true">
            <fwms:icon name="arrow-left" size="16" />
            <span>Go Back</span>
        </button>
    </div>
</div>

<%@ include file="../layout/footer.jspf" %>
