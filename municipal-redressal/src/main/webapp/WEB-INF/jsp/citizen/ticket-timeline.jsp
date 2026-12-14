<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Ticket ${complaint.ticketNo}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between mb-3">
        <a href="${pageContext.request.contextPath}/citizen/my-tickets" class="btn btn-sm btn-secondary">&larr; Back to My Tickets</a>
        <a href="${pageContext.request.contextPath}/citizen/complaints/${complaint.id}/receipt.pdf" class="btn btn-sm btn-outline-primary">Download PDF Receipt</a>
    </div>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <div class="card mb-4">
        <div class="card-header d-flex justify-content-between">
            <strong>${complaint.ticketNo} - ${complaint.category.categoryName}</strong>
            <span class="badge bg-primary">${complaint.status}</span>
        </div>
        <div class="card-body">
            <p><strong>Ward:</strong> ${complaint.ward.wardCode} (${complaint.ward.zoneName}) | <strong>Landmark:</strong> ${complaint.landmark}</p>
            <p><strong>Assigned Engineer:</strong> ${complaint.engineer != null ? complaint.engineer.fullName : 'Awaiting Assignment'}</p>
            <p><strong>Description:</strong> ${complaint.description}</p>
            <c:if test="${not empty complaint.initialPhotoPath}">
                <img src="${pageContext.request.contextPath}${complaint.initialPhotoPath}" style="max-height:200px" class="img-thumbnail"/>
            </c:if>
        </div>
    </div>

    <c:if test="${(complaint.status == 'RESOLVED' || complaint.status == 'CLOSED') && feedback == null}">
        <div class="card mb-4 border-success">
            <div class="card-header bg-success text-white">Submit Resolution Satisfaction Feedback</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/citizen/complaints/${complaint.id}/feedback">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="mb-3">
                        <label class="form-label">Are you satisfied with the resolution?</label>
                        <select name="decision" class="form-select" required>
                            <option value="SATISFIED">SATISFIED</option>
                            <option value="NOT_SATISFIED">NOT_SATISFIED</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Comments (Optional)</label>
                        <textarea name="comments" class="form-control" rows="2"></textarea>
                    </div>
                    <button type="submit" class="btn btn-success">Submit Feedback</button>
                </form>
            </div>
        </div>
    </c:if>

    <c:if test="${feedback != null}">
        <div class="alert alert-info"><strong>Your Feedback:</strong> ${feedback.decision} - "${feedback.comments}"</div>
    </c:if>

    <div class="card">
        <div class="card-header fw-bold">Status History &amp; Repair Proof</div>
        <ul class="list-group list-group-flush">
            <c:forEach var="log" items="${complaint.auditLogs}">
                <li class="list-group-item">
                    <div class="d-flex justify-content-between">
                        <span><strong>${log.newStatus}</strong> (by ${log.changedBy.fullName})</span>
                        <small class="text-muted">${log.changedAt}</small>
                    </div>
                    <p class="mb-1">${log.remarks}</p>
                    <c:if test="${not empty log.proofImagePath}">
                        <img src="${pageContext.request.contextPath}${log.proofImagePath}" style="max-height:180px" class="img-thumbnail mt-1"/>
                    </c:if>
                </li>
            </c:forEach>
        </ul>
    </div>
</div>
</body>
</html>