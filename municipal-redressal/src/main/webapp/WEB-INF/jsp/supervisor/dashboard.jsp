<!DOCTYPE html>
<html>
<head>
    <title>Ward Supervisor Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand">Municipal Portal_Ward Supervisor</span>
    <div>
        <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-sm btn-outline-light me-2">Dashboard</a>
        <a href="${pageContext.request.contextPath}/supervisor/complaints" class="btn btn-sm btn-outline-light me-2">All Complaints</a>
        <form action="${pageContext.request.contextPath}/logout" method="post" class="d-inline">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button type="submit" class="btn btn-sm btn-danger">Logout</button>
        </form>
    </div>
</nav>

<div class="container py-4">
    <h3 class="mb-4">Ward Performance &amp; SLA Overview</h3>

    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="card border-primary">
                <div class="card-body">
                    <h6 class="text-muted">Open Tickets</h6>
                    <h2>${openCount}</h2>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-warning">
                <div class="card-body">
                    <h6 class="text-muted">Pending Supervisor Review</h6>
                    <h2>${pendingReviewCount}</h2>
                    <a href="${pageContext.request.contextPath}/supervisor/complaints?status=PENDING_SUPERVISOR_REVIEW" class="small">Review Now &rarr;</a>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-danger">
                <div class="card-body">
                    <h6 class="text-muted">SLA Breaches</h6>
                    <h2 class="text-danger">${slaBreachCount}</h2>
                    <a href="${pageContext.request.contextPath}/supervisor/complaints?overdueOnly=true" class="small text-danger">View Overdue &rarr;</a>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-success">
                <div class="card-body">
                    <h6 class="text-muted">Resolved / Avg Time</h6>
                    <h2>${resolvedCount} <small class="fs-6 text-muted">(${avgResolutionHours} hrs)</small></h2>
                </div>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-header fw-bold">Complaints by Category</div>
        <div class="card-body">
            <table class="table table-bordered mb-0">
                <thead>
                    <tr><th>Category</th><th>Total Tickets</th></tr>
                </thead>
                <tbody>
                    <c:forEach var="row" items="${categoryCounts}">
                        <tr>
                            <td>${row[0]}</td>
                            <td>${row[1]}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>