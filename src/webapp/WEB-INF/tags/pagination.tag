<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="currentPage" required="true" type="java.lang.Integer" %>
<%@ attribute name="totalPages" required="true" type="java.lang.Integer" %>
<%@ attribute name="totalItems" required="true" type="java.lang.Long" %>
<%@ attribute name="pageSize" required="true" type="java.lang.Integer" %>
<%@ attribute name="baseUrl" required="true" type="java.lang.String" %>
<%@ attribute name="querySuffix" required="false" type="java.lang.String" %>
<c:if test="${totalItems > 0}">
    <c:set var="startItem" value="${(currentPage - 1) * pageSize + 1}" />
    <c:set var="endItem" value="${currentPage * pageSize > totalItems ? totalItems : currentPage * pageSize}" />
    <c:set var="sep" value="${baseUrl.contains('?') ? '&' : '?'}" />
    <c:set var="suffix" value="${empty querySuffix ? '' : querySuffix}" />
    <div class="fwms-pagination-bar">
        <div class="small text-muted tabular-nums">
            Showing <strong><c:out value="${startItem}" />–<c:out value="${endItem}" /></strong> of
            <strong><c:out value="${totalItems}" /></strong> records
        </div>
        <c:if test="${totalPages > 1}">
            <nav aria-label="Table pagination">
                <ul class="pagination fwms-pagination mb-0">
                    <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                        <c:choose>
                            <c:when test="${currentPage <= 1}">
                                <a class="page-link" href="#" tabindex="-1" aria-disabled="true">Previous</a>
                            </c:when>
                            <c:otherwise>
                                <a class="page-link" href="${baseUrl}${sep}page=${currentPage - 1}${suffix}">Previous</a>
                            </c:otherwise>
                        </c:choose>
                    </li>
                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <li class="page-item ${p == currentPage ? 'active' : ''}">
                            <a class="page-link" href="${baseUrl}${sep}page=${p}${suffix}"
                               <c:if test="${p == currentPage}">aria-current="page"</c:if>><c:out value="${p}" /></a>
                        </li>
                    </c:forEach>
                    <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                        <c:choose>
                            <c:when test="${currentPage >= totalPages}">
                                <a class="page-link" href="#" tabindex="-1" aria-disabled="true">Next</a>
                            </c:when>
                            <c:otherwise>
                                <a class="page-link" href="${baseUrl}${sep}page=${currentPage + 1}${suffix}">Next</a>
                            </c:otherwise>
                        </c:choose>
                    </li>
                </ul>
            </nav>
        </c:if>
    </div>
</c:if>
