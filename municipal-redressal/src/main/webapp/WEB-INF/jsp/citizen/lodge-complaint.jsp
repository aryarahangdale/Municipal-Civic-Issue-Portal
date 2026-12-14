<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lodge Complaint - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/citizen/my-tickets">Municipal Portal | Citizen</a>
    <a href="${pageContext.request.contextPath}/citizen/my-tickets" class="btn btn-outline-light btn-sm">My Tickets</a>
</nav>

<div class="container py-4" style="max-width: 650px;">
    <div class="card shadow-sm">
        <div class="card-header bg-primary text-white fw-bold">Lodge a Civic Issue</div>
        <div class="card-body">
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/citizen/complaints" enctype="multipart/form-data">
                <c:if test="${_csrf != null}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </c:if>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Ward <span class="text-danger">*</span></label>
                    <select name="wardId" class="form-select" required>
                        <option value="">-- Select Ward --</option>
                        <c:forEach var="w" items="${wards}">
                            <option value="${w.id}">${w.wardCode} - ${w.zoneName}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Issue Category <span class="text-danger">*</span></label>
                    <select name="categoryId" class="form-select" required>
                        <option value="">-- Select Category --</option>
                        <c:forEach var="c" items="${categories}">
                            <option value="${c.id}">${c.categoryName} (SLA: ${c.defaultSlaHours} hrs)</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Landmark / Location <span class="text-danger">*</span></label>
                    <input type="text" name="landmark" class="form-control" maxlength="160" placeholder="e.g., Near Central Bus Stand" required/>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Issue Description <span class="text-danger">*</span></label>
                    <textarea name="description" class="form-control" rows="4" maxlength="2000" placeholder="Describe the civic issue in detail..." required></textarea>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Initial Photo (Optional)</label>
                    <input type="file" name="photo" class="form-control" accept="image/jpeg,image/png"/>
                </div>

                <button type="submit" class="btn btn-primary w-100">Submit Complaint</button>
            </form>
        </div>
    </div>
</div>
</body>
</html>