<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<%@ attribute name="candidates" required="true" type="java.util.List" %>
<div class="modal fade" id="fwmsReassignModal" tabindex="-1"
     aria-labelledby="fwmsReassignModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <div class="d-flex align-items-center gap-2">
                    <span class="fwms-badge fwms-badge-accent px-2 py-2">
                        <fwms:icon name="repeat" size="18" />
                    </span>
                    <h2 class="modal-title h6 fw-bold mb-0" id="fwmsReassignModalTitle">
                        Reassign Course Allocation
                    </h2>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close dialog"></button>
            </div>
            <form method="post" action="#" data-reassign-form data-prevent-double-submit>
                <input type="hidden" name="redirectTo" value="list" data-reassign-redirect-to />
                <input type="hidden" name="sourceFacultyId" value="" data-reassign-source-faculty />
                <input type="hidden" name="departmentId" value="" data-reassign-department-id />
                <input type="hidden" name="academicYear" value="" data-reassign-academic-year />
                <input type="hidden" name="section" value="" data-reassign-section />
                <div class="modal-body">
                    <div class="fwms-hours-box mb-3">
                        <div class="small text-muted">Selected Course Allocation</div>
                        <div class="fw-bold mt-1" data-reassign-subject>—</div>
                        <div class="small text-muted mt-1">
                            Currently assigned to: <strong data-reassign-current-holder>—</strong>
                        </div>
                    </div>

                    <div class="mb-2">
                        <label for="reassignTargetFacultySelect" class="form-label">
                            Reassign To Active Faculty <span class="text-danger">*</span>
                        </label>
                        <select id="reassignTargetFacultySelect"
                                name="newFacultyId"
                                class="form-select"
                                data-reassign-select
                                required="required">
                            <option value="">-- Select Target Faculty Member --</option>
                            <c:forEach items="${candidates}" var="cand">
                                <option value="${cand.facultyId}">
                                    <c:out value="${cand.departmentCode}" /> &middot; <c:out value="${cand.fullName}" />
                                    (<c:out value="${cand.assignedHours}" />/<c:out value="${cand.maxWeeklyHours}" /> hrs &mdash;
                                    <fmt:formatNumber value="${cand.utilizationPct}" maxFractionDigits="1" minFractionDigits="1" />%)
                                </option>
                            </c:forEach>
                        </select>
                        <div class="form-text">
                            Weekly hour capacity limits apply automatically.
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-fwms-outline" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-fwms-primary" data-loading-text="Reassigning...">
                        <fwms:icon name="check" size="16" />
                        <span>Confirm Reassign</span>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
