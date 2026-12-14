<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Wards</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between mb-3">
        <h3>Manage Wards (CRUD)</h3>
        <div>
            <a href="${pageContext.request.contextPath}/supervisor/categories" class="btn btn-sm btn-outline-primary me-2">Manage Categories</a>
            <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-sm btn-secondary">&larr; Dashboard</a>
        </div>
    </div>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <div class="card mb-4">
        <div class="card-header fw-bold">${wardForm.id != null ? 'Edit Ward' : 'Add New Ward'}</div>
        <div class="card-body">
            <form:form method="post" action="${pageContext.request.contextPath}/supervisor/wards/save" modelAttribute="wardForm" class="row g-3">
                <form:hidden path="id"/>
                <div class="col-md-4">
                    <label class="form-label">Ward Code</label>
                    <form:input path="wardCode" cssClass="form-control" placeholder="e.g., W-04"/>
                    <form:errors path="wardCode" cssClass="text-danger small"/>
                </div>
                <div class="col-md-5">
                    <label class="form-label">Zone Name</label>
                    <form:input path="zoneName" cssClass="form-control" placeholder="e.g., East Zone"/>
                    <form:errors path="zoneName" cssClass="text-danger small"/>
                </div>
                <div class="col-md-3 d-flex align-items-end">
                    <button type="submit" class="btn btn-primary me-2">${wardForm.id != null ? 'Update' : 'Add Ward'}</button>
                    <c:if test="${wardForm.id != null}">
                        <a href="${pageContext.request.contextPath}/supervisor/wards" class="btn btn-outline-secondary">Cancel</a>
                    </c:if>
                </div>
            </form:form>
        </div>
    </div>

    <table class="table table-bordered bg-white shadow-sm">
        <thead class="table-dark"><tr><th>ID</th><th>Ward Code</th><th>Zone Name</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="w" items="${wards}">
                <tr>
                    <td>${w.id}</td>
                    <td>${w.wardCode}</td>
                    <td>${w.zoneName}</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/supervisor/wards?editId=${w.id}" class="btn btn-sm btn-warning">Edit</a>
                        <form method="post" action="${pageContext.request.contextPath}/supervisor/wards/${w.id}/delete" class="d-inline">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-sm btn-danger" onclick="return confirm('Delete this ward?')">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>