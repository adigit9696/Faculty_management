<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="title" required="false" type="java.lang.String" %>
<%@ attribute name="subtitle" required="false" type="java.lang.String" %>
<%@ attribute name="headerActions" required="false" fragment="true" %>
<%@ attribute name="footerContent" required="false" fragment="true" %>
<div class="fwms-card overflow-hidden">
    <c:if test="${not empty title or not empty headerActions}">
        <div class="fwms-card-header">
            <div>
                <c:if test="${not empty title}">
                    <h2 class="h6 fw-bold mb-0"><c:out value="${title}" /></h2>
                </c:if>
                <c:if test="${not empty subtitle}">
                    <p class="text-muted small mb-0 mt-1"><c:out value="${subtitle}" /></p>
                </c:if>
            </div>
            <c:if test="${not empty headerActions}">
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <jsp:invoke fragment="headerActions" />
                </div>
            </c:if>
        </div>
    </c:if>
    <div class="table-responsive">
        <jsp:doBody />
    </div>
    <c:if test="${not empty footerContent}">
        <jsp:invoke fragment="footerContent" />
    </c:if>
</div>
