<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Work Order ${complaint.ticketNo}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <a href="${pageContext.request.contextPath}/engineer/work-orders" class="btn btn-sm btn-secondary mb-3">&larr; Back to Work Orders</a>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <c:if test="${complaint.status == 'NOT_RESOLVED'}">
        <div class="alert alert-danger">
            <strong>Supervisor Rejected Previous Submission (NOT_RESOLVED):</strong> Check the latest supervisor remark below, fix the issue, and resubmit for review.
        </div>
    </c:if>

    <div class="card mb-4">
        <div class="card-header d-flex justify-content-between">
            <strong>${complaint.ticketNo} - ${complaint.category.categoryName}</strong>
            <span class="badge bg-primary">${complaint.status}</span>
        </div>
        <div class="card-body">
            <p><strong>Ward:</strong> ${complaint.ward.wardCode} (${complaint.ward.zoneName}) | <strong>Landmark:</strong> ${complaint.landmark}</p>
            <p><strong>Description:</strong> ${complaint.description}</p>
            <c:if test="${not empty complaint.initialPhotoPath}">
                <p><strong>Citizen Photo:</strong><br><img src="${pageContext.request.contextPath}${complaint.initialPhotoPath}" style="max-height:200px" class="img-thumbnail"/></p>
            </c:if>
        </div>
    </div>

    <c:if test="${complaint.status == 'ASSIGNED' || complaint.status == 'NOT_RESOLVED'}">
        <div class="card mb-4 border-primary">
            <div class="card-header bg-primary text-white">Start / Resume Field Work</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/engineer/complaints/${complaint.id}/start">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="mb-3">
                        <label class="form-label">Initial Inspection Remarks</label>
                        <textarea name="remarks" class="form-control" rows="2" placeholder="Arrived on site / starting repair..."></textarea>
                    </div>
                    <button type="submit" class="btn btn-primary">Mark IN_PROGRESS</button>
                </form>
            </div>
        </div>
    </c:if>

    <c:if test="${complaint.status == 'IN_PROGRESS'}">
        <div class="card mb-4 border-success">
            <div class="card-header bg-success text-white">Submit Completed Work for Supervisor Review</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/engineer/complaints/${complaint.id}/submit-for-review" enctype="multipart/form-data">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="mb-3">
                        <label class="form-label">Repair Completion Remarks (Required)</label>
                        <textarea name="remarks" class="form-control" rows="3" required placeholder="Describe work completed..."></textarea>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">After-Repair Proof Photo (Required, JPG/PNG)</label>
                        <input type="file" name="proofPhoto" class="form-control" accept="image/png,image/jpeg" required/>
                    </div>
                    <button type="submit" class="btn btn-success">Submit for Supervisor Review</button>
                </form>
            </div>
        </div>
    </c:if>

    <div class="card">
        <div class="card-header fw-bold">Audit Timeline</div>
        <ul class="list-group list-group-flush">
            <c:forEach var="log" items="${complaint.auditLogs}">
                <li class="list-group-item">
                    <div class="d-flex justify-content-between">
                        <span><strong>${log.oldStatus} &rarr; ${log.newStatus}</strong> by ${log.changedBy.fullName}</span>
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