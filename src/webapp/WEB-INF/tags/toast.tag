<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<div class="toast-container fwms-toast-container" aria-live="polite" aria-atomic="true">
    <c:if test="${not empty successMessage}">
        <div class="toast fwms-toast fwms-toast-success show" role="status" data-fwms-toast>
            <div class="d-flex align-items-start gap-2 p-3">
                <span class="text-success mt-1"><fwms:icon name="check-circle" size="18" /></span>
                <div class="flex-grow-1 small fw-medium"><c:out value="${successMessage}" /></div>
                <button type="button" class="btn-close ms-2" data-bs-dismiss="toast" aria-label="Dismiss notification"></button>
            </div>
        </div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="toast fwms-toast fwms-toast-error show" role="alert" data-fwms-toast>
            <div class="d-flex align-items-start gap-2 p-3">
                <span class="text-danger mt-1"><fwms:icon name="alert-circle" size="18" /></span>
                <div class="flex-grow-1 small fw-medium"><c:out value="${errorMessage}" /></div>
                <button type="button" class="btn-close ms-2" data-bs-dismiss="toast" aria-label="Dismiss notification"></button>
            </div>
        </div>
    </c:if>
    <c:if test="${not empty warningMessage}">
        <div class="toast fwms-toast fwms-toast-warning show" role="status" data-fwms-toast>
            <div class="d-flex align-items-start gap-2 p-3">
                <span class="text-warning mt-1"><fwms:icon name="alert-triangle" size="18" /></span>
                <div class="flex-grow-1 small fw-medium"><c:out value="${warningMessage}" /></div>
                <button type="button" class="btn-close ms-2" data-bs-dismiss="toast" aria-label="Dismiss notification"></button>
            </div>
        </div>
    </c:if>
    <c:if test="${not empty infoMessage}">
        <div class="toast fwms-toast fwms-toast-info show" role="status" data-fwms-toast>
            <div class="d-flex align-items-start gap-2 p-3">
                <span class="text-primary mt-1"><fwms:icon name="info" size="18" /></span>
                <div class="flex-grow-1 small fw-medium"><c:out value="${infoMessage}" /></div>
                <button type="button" class="btn-close ms-2" data-bs-dismiss="toast" aria-label="Dismiss notification"></button>
            </div>
        </div>
    </c:if>
</div>
