<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Civic Complaints</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary px-4">
    <span class="navbar-brand">Municipal Portal | Citizen Dashboard</span>
    <div>
        <a href="${pageContext.request.contextPath}/citizen/lodge" class="btn btn-sm btn-light me-2">+ Lodge Complaint</a>
        <form action="${pageContext.request.contextPath}/logout" method="post" class="d-inline">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button type="submit" class="btn btn-sm btn-outline-light">Logout</button>
        </form>
    </div>
</nav>
<div class="container py-4">
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <h3 class="mb-3">My Submitted Grievances</h3>
    <div class="table-responsive bg-white rounded shadow-sm">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>Ticket #</th><th>Ward</th><th>Category</th><th>Priority</th><th>SLA Deadline</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${ticketPage.content}">
                    <tr>
                        <td class="fw-bold">${c.ticketNo}</td>
                        <td>${c.ward.wardCode}</td>
                        <td>${c.category.categoryName}</td>
                        <td>${c.priority}</td>
                        <td>${c.slaDeadline}</td>
                        <td><span class="badge bg-info text-dark">${c.status}</span></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/citizen/complaints/${c.id}" class="btn btn-sm btn-primary">Track</a>
                            <a href="${pageContext.request.contextPath}/citizen/complaints/${c.id}/receipt.pdf" class="btn btn-sm btn-outline-secondary">PDF Receipt</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ticketPage.content}">
                    <tr><td colspan="7" class="text-center py-4 text-muted">No complaints submitted yet.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>