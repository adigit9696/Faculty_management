<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<%@ attribute name="departments" required="true" type="java.util.List" %>
<div class="modal fade" id="fwmsMoveDeptModal" tabindex="-1"
     aria-labelledby="fwmsMoveDeptModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h2 class="modal-title h6 fw-bold mb-0" id="fwmsMoveDeptModalTitle">
                    Assign Department
                </h2>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close dialog"></button>
            </div>
            <form method="post" action="#" data-move-dept-form data-prevent-double-submit>
                <input type="hidden" name="redirectTo" value="list" data-move-dept-redirect-to />
                <input type="hidden" name="sourceDepartmentId" value="" data-move-dept-source />
                <div class="modal-body">
                    <p class="small text-muted mb-3">
                        Select the department for <strong class="text-body" data-move-dept-teacher>—</strong>.
                    </p>
                    <div>
                        <label for="moveDeptSelect" class="form-label">Department</label>
                        <select id="moveDeptSelect"
                                name="departmentId"
                                class="form-select"
                                data-move-dept-select
                                required="required">
                            <c:forEach items="${departments}" var="dept">
                                <option value="${dept.id}">
                                    <c:out value="${dept.code}" /> &mdash; <c:out value="${dept.name}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-fwms-outline" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-fwms-primary" data-loading-text="Saving...">
                        Save Department
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
