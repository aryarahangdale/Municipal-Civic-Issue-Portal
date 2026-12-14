<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Ticket ${complaint.ticketNo}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <a href="${pageContext.request.contextPath}/supervisor/complaints" class="btn btn-sm btn-secondary mb-3">&larr; Back to Queue</a>

    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <div class="card mb-4">
        <div class="card-header d-flex justify-content-between">
            <strong>Ticket: ${complaint.ticketNo} (${complaint.category.categoryName})</strong>
            <span class="badge bg-primary">${complaint.status}</span>
        </div>
        <div class="card-body">
            <p><strong>Ward:</strong> ${complaint.ward.wardCode} (${complaint.ward.zoneName}) | <strong>Landmark:</strong> ${complaint.landmark}</p>
            <p><strong>Citizen:</strong> ${complaint.citizen.fullName} | <strong>Assigned Engineer:</strong> ${complaint.engineer != null ? complaint.engineer.fullName : 'None'}</p>
            <p><strong>Priority:</strong> ${complaint.priority != null ? complaint.priority : 'Not assigned'}</p>
            <p><strong>Description:</strong> ${complaint.description}</p>
            <c:if test="${not empty complaint.initialPhotoPath}">
                <p><strong>Citizen Photo:</strong><br><img src="${pageContext.request.contextPath}${complaint.initialPhotoPath}" style="max-height:200px" class="img-thumbnail"/></p>
            </c:if>
            <c:if test="${feedback != null}">
                <div class="alert alert-info mt-3 mb-0">
                    <strong>Citizen Satisfaction Feedback:</strong> ${feedback.decision} - "${feedback.comments}"
                </div>
            </c:if>
        </div>
    </div>

    <!-- Assign Engineer (SUBMITTED or REOPENED) -->
    <c:if test="${complaint.status == 'SUBMITTED' || complaint.status == 'REOPENED'}">
        <div class="card mb-4 border-primary">
            <div class="card-header bg-primary text-white">Assign Field Engineer</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/supervisor/complaints/${complaint.id}/assign">
                    <div class="mb-3">
                        <label class="form-label">Select Engineer</label>
                        <select name="engineerId" class="form-select" required>
                            <c:forEach var="eng" items="${engineers}">
                                <option value="${eng.id}">${eng.fullName} (${eng.email})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Priority</label>
                        <select name="priority" class="form-select" required>
                            <option value="">-- Select Priority --</option>
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM">MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Assignment Instructions (Optional)</label>
                        <input type="text" name="remarks" class="form-control"/>
                    </div>
                    <button type="submit" class="btn btn-primary">Assign Engineer</button>
                </form>
            </div>
        </div>
    </c:if>

    <!-- Supervisor Verification (PENDING_SUPERVISOR_REVIEW) -->
    <c:if test="${complaint.status == 'PENDING_SUPERVISOR_REVIEW'}">
        <div class="row g-3 mb-4">
            <div class="col-md-6">
                <div class="card border-success h-100">
                    <div class="card-header bg-success text-white">Approve Repair</div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/supervisor/complaints/${complaint.id}/approve">
                            <div class="mb-3">
                                <label class="form-label">Approval Remarks (Optional)</label>
                                <textarea name="remarks" class="form-control" rows="2"></textarea>
                            </div>
                            <button type="submit" class="btn btn-success">Approve &amp; Mark RESOLVED</button>
                        </form>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="card border-danger h-100">
                    <div class="card-header bg-danger text-white">Reject Work (Send Back for Rework)</div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/supervisor/complaints/${complaint.id}/reject">
                            <div class="mb-3">
                                <label class="form-label">Rejection Reason (Required)</label>
                                <textarea name="remarks" class="form-control" rows="2" required placeholder="Explain what still needs fixing..."></textarea>
                            </div>
                            <button type="submit" class="btn btn-danger">Reject as NOT_RESOLVED</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

    <!-- Close or Reopen (RESOLVED or CLOSED) -->
    <c:if test="${complaint.status == 'RESOLVED' || complaint.status == 'CLOSED'}">
        <div class="row g-3 mb-4">
            <c:if test="${complaint.status == 'RESOLVED'}">
                <div class="col-md-6">
                    <div class="card border-secondary h-100">
                        <div class="card-header bg-secondary text-white">Close Ticket</div>
                        <div class="card-body">
                            <form method="post" action="${pageContext.request.contextPath}/supervisor/complaints/${complaint.id}/close">
                                <div class="mb-3">
                                    <label class="form-label">Closure Note (Optional)</label>
                                    <input type="text" name="remarks" class="form-control"/>
                                </div>
                                <button type="submit" class="btn btn-secondary">Close Complaint</button>
                            </form>
                        </div>
                    </div>
                </div>
            </c:if>
            <div class="col-md-6">
                <div class="card border-warning h-100">
                    <div class="card-header bg-warning">Independent Supervisor Reopen</div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/supervisor/complaints/${complaint.id}/reopen">
                            <div class="mb-3">
                                <label class="form-label">Reopen Reason (Required)</label>
                                <input type="text" name="remarks" class="form-control" required placeholder="Reason for reopening..."/>
                            </div>
                            <button type="submit" class="btn btn-warning">Reopen Ticket</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

    <!-- Audit Timeline -->
    <div class="card">
        <div class="card-header fw-bold">Audit History &amp; Repair Proof</div>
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