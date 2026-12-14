<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Ward Supervisor Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark px-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/supervisor/dashboard">
        Municipal Portal | Ward Supervisor
    </a>
    <div class="ms-auto d-flex gap-2">
        <a href="${pageContext.request.contextPath}/supervisor/wards" class="btn btn-outline-light btn-sm">Manage Wards</a>
        <a href="${pageContext.request.contextPath}/supervisor/complaints" class="btn btn-warning btn-sm fw-semibold">Complaint Queue</a>
        <a href="${pageContext.request.contextPath}/supervisor/categories" class="btn btn-outline-light btn-sm">Manage Categories</a>
        <a href="${pageContext.request.contextPath}/supervisor/staff" class="btn btn-outline-info btn-sm">Manage Staff</a>
        <form method="post" action="${pageContext.request.contextPath}/logout" class="d-inline">
            <c:if test="${_csrf != null}">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </c:if>
            <button type="submit" class="btn btn-danger btn-sm">Logout</button>
        </form>
    </div>
</nav>

<div class="container py-4">

    <c:if test="${not empty success}">
        <div class="alert alert-success">${success}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <!-- KPI Summary Cards -->
    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="card border-primary shadow-sm h-100">
                <div class="card-body">
                    <div class="text-muted small fw-semibold">Total Complaints</div>
                    <div class="fs-3 fw-bold text-primary mt-1">${totalComplaints != null ? totalComplaints : 0}</div>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-warning shadow-sm h-100">
                <div class="card-body">
                    <div class="text-muted small fw-semibold">Open / Pending Review</div>
                    <div class="fs-3 fw-bold text-warning mt-1">${openCount != null ? openCount : 0}</div>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-success shadow-sm h-100">
                <div class="card-body">
                    <div class="text-muted small fw-semibold">Resolved / Closed</div>
                    <div class="fs-3 fw-bold text-success mt-1">${resolvedCount != null ? resolvedCount : 0}</div>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card border-danger shadow-sm h-100">
                <div class="card-body">
                    <div class="text-muted small fw-semibold">SLA Breached / Escalated</div>
                    <div class="fs-3 fw-bold text-danger mt-1">${escalatedCount != null ? escalatedCount : 0}</div>
                </div>
            </div>
        </div>
    </div>

    <!-- Filter Bar -->
    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <form method="get" action="${pageContext.request.contextPath}/supervisor/dashboard" class="row g-3 align-items-end">
                <div class="col-md-3">
                    <label class="form-label fw-semibold">Status</label>
                    <select name="status" class="form-select">
                        <option value="">All Statuses</option>
                        <c:forEach var="st" items="${statuses}">
                            <option value="${st}" ${selectedStatus == st ? 'selected' : ''}>${st}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-3">
                    <label class="form-label fw-semibold">Ward</label>
                    <select name="wardId" class="form-select">
                        <option value="">All Wards</option>
                        <c:forEach var="w" items="${wards}">
                            <option value="${w.id}" ${selectedWardId == w.id ? 'selected' : ''}>${w.wardCode} - ${w.zoneName}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-3">
                    <label class="form-label fw-semibold">Category</label>
                    <select name="categoryId" class="form-select">
                        <option value="">All Categories</option>
                        <c:forEach var="c" items="${categories}">
                            <option value="${c.id}" ${selectedCategoryId == c.id ? 'selected' : ''}>${c.categoryName}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-primary w-100">Filter</button>
                    <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-outline-secondary">Reset</a>
                </div>
            </form>
        </div>
    </div>

    <!-- Complaints Table -->
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>Ticket #</th>
                        <th>Ward</th>
                        <th>Category</th>
                        <th>Citizen</th>
                        <th>Assigned Engineer</th>
                        <th>Priority</th>
                        <th>SLA Deadline</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty complaints}">
                            <tr>
                                <td colspan="9" class="text-center text-muted py-4">
                                    No complaints found matching the selected filters.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="item" items="${complaints}">
                                <tr>
                                    <td class="fw-bold">${item.ticketNo}</td>
                                    <td>${item.ward.wardCode} - ${item.ward.zoneName}</td>
                                    <td>${item.category.categoryName}</td>
                                    <td>${item.citizen.fullName}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.engineer != null}">${item.engineer.fullName}</c:when>
                                            <c:otherwise><span class="text-muted fst-italic">Unassigned</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span class="badge ${item.priority == 'CRITICAL' ? 'bg-danger' : (item.priority == 'HIGH' ? 'bg-warning text-dark' : 'bg-secondary')}">
                                            ${item.priority != null ? item.priority : 'Unassigned'}
                                        </span>
                                    </td>
                                    <td>${item.slaDeadline}</td>
                                    <td>
                                        <span class="badge ${item.status == 'PENDING_SUPERVISOR_REVIEW' ? 'bg-warning text-dark' : (item.status == 'RESOLVED' || item.status == 'CLOSED' ? 'bg-success' : (item.status == 'NOT_RESOLVED' ? 'bg-danger' : 'bg-primary'))}">
                                            ${item.status}
                                        </span>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/supervisor/complaints/${item.id}" class="btn btn-sm btn-outline-primary">
                                            Review / Assign
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

</div>
</body>
</html>