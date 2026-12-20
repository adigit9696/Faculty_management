<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ attribute name="assignedHours" required="true" type="java.lang.Integer" %>
<%@ attribute name="maxHours" required="true" type="java.lang.Integer" %>
<%@ attribute name="utilizationPct" required="true" type="java.lang.Double" %>
<%@ attribute name="status" required="true" type="java.lang.String" %>
<c:set var="barWidth" value="${utilizationPct > 100 ? 100 : (utilizationPct < 0 ? 0 : utilizationPct)}" />
<c:set var="fillClass" value="${status == 'OVERLOADED' ? 'over' : (status == 'OPTIMAL' ? 'optimal' : 'under')}" />
<div class="fwms-workload-meter">
    <div class="fwms-progress-track" role="progressbar"
         aria-valuenow="${utilizationPct}" aria-valuemin="0" aria-valuemax="100"
         aria-label="Workload utilization ${utilizationPct}%">
        <div class="fwms-progress-fill ${fillClass}" style="width: ${barWidth}%;"></div>
    </div>
    <span class="font-mono-num fw-semibold small text-nowrap">
        <fmt:formatNumber value="${utilizationPct}" maxFractionDigits="1" minFractionDigits="1" />%
    </span>
</div>
<div class="font-mono-num text-muted" style="font-size: 0.75rem;">
    <c:out value="${assignedHours}" /> / <c:out value="${maxHours}" /> hrs
</div>
