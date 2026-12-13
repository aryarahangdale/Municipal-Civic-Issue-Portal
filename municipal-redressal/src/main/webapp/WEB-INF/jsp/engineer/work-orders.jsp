<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Field Engineer Work Orders</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-success px-4">
    <span class="navbar-brand">Municipal Portal | Field Engineer</span>
    <form action="${pageContext.request.contextPath}/logout" method="post" class="d-inline">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <button type="submit" class="btn btn-sm btn-outline-light">Logout</button>
    </form>
</nav>
<div class="container py-4">
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
    <h3 class="mb-3">My Assigned Work Orders</h3>
    <div class="table-responsive bg-white rounded shadow-sm">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>Ticket #</th><th>Ward</th><th>Category</th><th>Priority</th><th>SLA Deadline</th><th>Status</th><th>Action</th></tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${workOrders}">
                    <tr class="${c.status == 'NOT_RESOLVED' ? 'table-danger' : ''}">
                        <td class="fw-bold">
                            ${c.ticketNo}
                            <c:if test="${c.escalated}"><span class="badge bg-danger ms-1">ESCALATED</span></c:if>
                        </td>
                        <td>${c.ward.wardCode}</td>
                        <td>${c.category.categoryName}</td>
                        <td>${c.priority}</td>
                        <td>${c.slaDeadline}</td>
                        <td><span class="badge bg-warning text-dark">${c.status}</span></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/engineer/complaints/${c.id}" class="btn btn-sm btn-success">Open Work Order</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty workOrders}">
                    <tr><td colspan="7" class="text-center py-4 text-muted">No work orders assigned yet.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>