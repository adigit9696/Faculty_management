<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<%@ attribute name="status" required="true" type="java.lang.String" %>
<%@ attribute name="text" required="false" type="java.lang.String" %>
<c:choose>
    <c:when test="${status == 'OVERLOADED'}">
        <span class="fwms-badge fwms-badge-over">
            <fwms:icon name="alert-triangle" size="13" />
            <span><c:out value="${empty text ? 'Overloaded' : text}" /></span>
        </span>
    </c:when>
    <c:when test="${status == 'OPTIMAL' || status == 'ACTIVE' || status == 'ALLOCATED'}">
        <span class="fwms-badge fwms-badge-optimal">
            <fwms:icon name="check-circle" size="13" />
            <span>
                <c:choose>
                    <c:when test="${not empty text}"><c:out value="${text}" /></c:when>
                    <c:when test="${status == 'ACTIVE'}">Active</c:when>
                    <c:when test="${status == 'ALLOCATED'}">Allocated</c:when>
                    <c:otherwise>Optimal</c:otherwise>
                </c:choose>
            </span>
        </span>
    </c:when>
    <c:when test="${status == 'UNDER_LOADED'}">
        <span class="fwms-badge fwms-badge-under">
            <fwms:icon name="info" size="13" />
            <span><c:out value="${empty text ? 'Under-loaded' : text}" /></span>
        </span>
    </c:when>
    <c:when test="${status == 'WARNING' || status == 'UNALLOCATED'}">
        <span class="fwms-badge fwms-badge-warn">
            <fwms:icon name="alert-circle" size="13" />
            <span><c:out value="${empty text ? (status == 'UNALLOCATED' ? 'Unallocated' : 'Warning') : text}" /></span>
        </span>
    </c:when>
    <c:when test="${status == 'INACTIVE'}">
        <span class="fwms-badge fwms-badge-neutral">
            <fwms:icon name="power" size="13" />
            <span><c:out value="${empty text ? 'Inactive' : text}" /></span>
        </span>
    </c:when>
    <c:otherwise>
        <span class="fwms-badge fwms-badge-neutral">
            <span><c:out value="${empty text ? status : text}" /></span>
        </span>
    </c:otherwise>
</c:choose>
