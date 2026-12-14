<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Categories</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between mb-3">
        <h3>Manage Issue Categories (CRUD)</h3>
        <div>
            <a href="${pageContext.request.contextPath}/supervisor/wards" class="btn btn-sm btn-outline-primary me-2">Manage Wards</a>
            <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-sm btn-secondary">&larr; Dashboard</a>
        </div>
    </div>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <div class="card mb-4">
        <div class="card-header fw-bold">${categoryForm.id != null ? 'Edit Category' : 'Add New Category'}</div>
        <div class="card-body">
            <form:form method="post" action="${pageContext.request.contextPath}/supervisor/categories/save" modelAttribute="categoryForm" class="row g-3">
                <form:hidden path="id"/>
                <div class="col-md-5">
                    <label class="form-label">Category Name</label>
                    <form:input path="categoryName" cssClass="form-control" placeholder="e.g., Drainage Overflow"/>
                    <form:errors path="categoryName" cssClass="text-danger small"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Default SLA (Hours)</label>
                    <form:input path="defaultSlaHours" type="number" cssClass="form-control"/>
                    <form:errors path="defaultSlaHours" cssClass="text-danger small"/>
                </div>
                <div class="col-md-3 d-flex align-items-end">
                    <button type="submit" class="btn btn-primary me-2">${categoryForm.id != null ? 'Update' : 'Add Category'}</button>
                    <c:if test="${categoryForm.id != null}">
                        <a href="${pageContext.request.contextPath}/supervisor/categories" class="btn btn-outline-secondary">Cancel</a>
                    </c:if>
                </div>
            </form:form>
        </div>
    </div>

    <table class="table table-bordered bg-white shadow-sm">
        <thead class="table-dark"><tr><th>ID</th><th>Category Name</th><th>Default SLA (Hours)</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="cat" items="${categories}">
                <tr>
                    <td>${cat.id}</td>
                    <td>${cat.categoryName}</td>
                    <td>${cat.defaultSlaHours} hrs</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/supervisor/categories?editId=${cat.id}" class="btn btn-sm btn-warning">Edit</a>
                        <form method="post" action="${pageContext.request.contextPath}/supervisor/categories/${cat.id}/delete" class="d-inline">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-sm btn-danger" onclick="return confirm('Delete this category?')">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>