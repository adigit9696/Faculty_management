<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="message" required="true" type="java.lang.String" %>
<%@ attribute name="iconName" required="false" type="java.lang.String" %>
<%@ attribute name="actionLabel" required="false" type="java.lang.String" %>
<%@ attribute name="actionUrl" required="false" type="java.lang.String" %>
<%@ attribute name="resetLabel" required="false" type="java.lang.String" %>
<%@ attribute name="resetUrl" required="false" type="java.lang.String" %>
<div class="fwms-empty-state">
    <div class="fwms-empty-icon">
        <fwms:icon name="${empty iconName ? 'file-search' : iconName}" size="24" />
    </div>
    <h3 class="h6 fw-bold mb-2"><c:out value="${title}" /></h3>
    <p class="small text-muted mb-4"><c:out value="${message}" /></p>
    <div class="d-flex flex-wrap justify-content-center gap-2">
        <c:if test="${not empty resetUrl}">
            <a href="${resetUrl}" class="btn btn-fwms-outline">
                <fwms:icon name="rotate-ccw" size="15" />
                <span><c:out value="${empty resetLabel ? 'Reset Filters' : resetLabel}" /></span>
            </a>
        </c:if>
        <c:if test="${not empty actionUrl}">
            <a href="${actionUrl}" class="btn btn-fwms-primary">
                <fwms:icon name="plus" size="15" />
                <span><c:out value="${actionLabel}" /></span>
            </a>
        </c:if>
        <jsp:doBody />
    </div>
</div>
