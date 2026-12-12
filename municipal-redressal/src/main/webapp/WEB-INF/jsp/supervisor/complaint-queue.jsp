<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Supervisor Complaint Queue</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand">Municipal Portal — Ward Supervisor</span>
    <div>
        <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-sm btn-outline-light me-2">Dashboard</a>
        <a href="${pageContext.request.contextPath}/supervisor/complaints" class="btn btn-sm btn-outline-light">All Complaints</a>
    </div>
</nav>

<div class="container py-4">
    <h3 class="mb-3">Complaint Management Queue</h3>

    <form method="get" action="${pageContext.request.contextPath}/supervisor/complaints" class="row g-2 bg-white p-3 rounded shadow-sm mb-4">
        <div class="col-md-3">
            <select name="status" class="form-select">
                <option value="">-- All Statuses --</option>
                <c:forEach var="st" items="${statuses}">
                    <option value="${st}" ${st == selectedStatus ? 'selected' : ''}>${st}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3">
            <select name="wardId" class="form-select">
                <option value="">-- All Wards --</option>
                <c:forEach var="w" items="${wards}">
                    <option value="${w.id}" ${w.id == selectedWardId ? 'selected' : ''}>${w.wardCode} - ${w.zoneName}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3">
            <select name="categoryId" class="form-select">
                <option value="">-- All Categories --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${cat.id == selectedCategoryId ? 'selected' : ''}>${cat.categoryName}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3 d-flex align-items-center gap-2">
            <div class="form-check">
                <input class="form-check-input" type="checkbox" name="overdueOnly" value="true" id="overdueCheck" ${overdueOnly ? 'checked' : ''}>
                <label class="form-check-label" for="overdueCheck">SLA Breached</label>
            </div>
            <button type="submit" class="btn btn-primary ms-auto">Filter</button>
        </div>
    </form>

    <div class="table-responsive bg-white rounded shadow-sm">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr>
                    <th>Ticket #</th>
                    <th>Ward</th>
                    <th>Category</th>
                    <th>Priority</th>
                    <th>Engineer</th>
                    <th>SLA Deadline</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${complaints}">
                    <tr class="${c.status == 'PENDING_SUPERVISOR_REVIEW' ? 'table-warning' : ''}">
                        <td class="fw-bold">
                            ${c.ticketNo}
                            <c:if test="${c.escalated}"><span class="badge bg-danger ms-1">ESCALATED</span></c:if>
                        </td>
                        <td>${c.ward.wardCode}</td>
                        <td>${c.category.categoryName}</td>
                        <td><span class="badge bg-secondary">${c.priority}</span></td>
                        <td>${c.engineer != null ? c.engineer.fullName : 'Unassigned'}</td>
                        <td>${c.slaDeadline}</td>
                        <td><span class="badge bg-info text-dark">${c.status}</span></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/supervisor/complaints/${c.id}" class="btn btn-sm btn-primary">Manage</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty complaints}">
                    <tr><td colspan="8" class="text-center py-4 text-muted">No complaints match your filters.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>