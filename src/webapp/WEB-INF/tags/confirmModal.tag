<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<div class="modal fade" id="fwmsConfirmModal" tabindex="-1"
     aria-labelledby="fwmsConfirmModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <div class="d-flex align-items-center gap-2">
                    <span class="fwms-badge fwms-badge-over px-2 py-2">
                        <fwms:icon name="alert-triangle" size="18" />
                    </span>
                    <h2 class="modal-title h6 fw-bold mb-0" id="fwmsConfirmModalTitle" data-confirm-title>
                        Confirm Action
                    </h2>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close dialog"></button>
            </div>
            <div class="modal-body">
                <p class="mb-3" data-confirm-message>Are you sure you want to proceed?</p>
                <div class="alert alert-warning d-flex align-items-start gap-2 mb-0 d-none" role="note" data-confirm-warning-box>
                    <fwms:icon name="alert-circle" size="16" cssClass="mt-1" />
                    <span class="small" data-confirm-warning></span>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-fwms-outline" data-bs-dismiss="modal">Cancel</button>
                <form method="post" action="#" class="d-inline" data-confirm-form data-prevent-double-submit>
                    <button type="submit" class="btn btn-fwms-danger" data-confirm-submit data-loading-text="Processing...">
                        Confirm Delete
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>
