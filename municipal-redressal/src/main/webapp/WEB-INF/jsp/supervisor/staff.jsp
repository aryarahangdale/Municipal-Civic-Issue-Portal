<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Staff - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between mb-3">
        <h3>Manage Supervisors &amp; Field Engineers</h3>
        <div>
            <a href="${pageContext.request.contextPath}/supervisor/wards" class="btn btn-sm btn-outline-primary me-2">Manage Wards</a>
            <a href="${pageContext.request.contextPath}/supervisor/categories" class="btn btn-sm btn-outline-primary me-2">Manage Categories</a>
            <a href="${pageContext.request.contextPath}/supervisor/dashboard" class="btn btn-sm btn-secondary">&larr; Dashboard</a>
        </div>
    </div>

    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <div class="card mb-4 shadow-sm">
        <div class="card-header bg-dark text-white fw-bold">Add New Supervisor or Field Engineer</div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/supervisor/staff/create" class="row g-3">
                <c:if test="${_csrf != null}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </c:if>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Full Name *</label>
                    <input type="text" name="fullName" class="form-control" required placeholder="e.g., Rohan Sharma"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Email ID *</label>
                    <input type="email" name="email" class="form-control" required placeholder="rohan@municipal.gov.in"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Phone</label>
                    <input type="text" name="phone" class="form-control" maxlength="10" placeholder="9876543210"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Password *</label>
                    <input type="password" name="password" class="form-control" minlength="6" required placeholder="Min 6 characters"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Role *</label>
                    <select name="role" class="form-select" required>
                        <option value="ENGINEER">Field Engineer</option>
                        <option value="SUPERVISOR">Ward Supervisor (Admin)</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Assigned Ward (Optional)</label>
                    <select name="wardId" class="form-select">
                        <option value="">-- All Wards / None --</option>
                        <c:forEach var="w" items="${wards}">
                            <option value="${w.id}">${w.wardCode} - ${w.zoneName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12">
                    <button type="submit" class="btn btn-primary">Create Staff Account</button>
                </div>
            </form>
        </div>
    </div>

    <div class="table-responsive bg-white rounded shadow-sm">
        <table class="table table-bordered table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Assigned Ward</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="u" items="${staffList}">
                    <c:if test="${u.email != 'system@local'}">
                        <tr>
                            <td>${u.id}</td>
                            <td class="fw-semibold">${u.fullName}</td>
                            <td>${u.email}</td>
                            <td>${u.phone}</td>
                            <td>
                                <span class="badge ${u.role == 'SUPERVISOR' ? 'bg-danger' : 'bg-success'}">${u.role}</span>
                            </td>
                            <td>${u.ward != null ? u.ward.wardCode : 'All / Unassigned'}</td>
                        </tr>
                    </c:if>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>