<%@ page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lodge Complaint - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/citizen/my-tickets">Municipal Portal - Citizen</a>
    <a href="${pageContext.request.contextPath}/citizen/my-tickets" class="btn btn-outline-light btn-sm">My Tickets</a>
</nav>
<div class="container py-4" style="max-width: 650px">
    <div class="card shadow-sm">
        <div class="card-header bg-primary text-white fw-bold">Lodge a Civic Issue</div>
        <div class="card-body">
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form:form method="post" action="${pageContext.request.contextPath}/citizen/lodge"
                       modelAttribute="complaintDTO" enctype="multipart/form-data">
                <div class="mb-3">
                    <label class="form-label fw-semibold">Ward <span class="text-danger">*</span></label>
                    <form:select path="wardId" cssClass="form-select">
                        <form:option value="" label="-- Select Ward --"/>
                        <c:forEach var="w" items="${wards}">
                            <form:option value="${w.id}">${w.wardCode} - ${w.zoneName}</form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="wardId" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Issue Category <span class="text-danger">*</span></label>
                    <form:select path="categoryId" cssClass="form-select">
                        <form:option value="" label="-- Select Category --"/>
                        <c:forEach var="c" items="${categories}">
                            <form:option value="${c.id}">${c.categoryName} (SLA: ${c.defaultSlaHours} hrs)</form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="categoryId" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Landmark / Location <span class="text-danger">*</span></label>
                    <form:input path="landmark" cssClass="form-control" maxlength="160" placeholder="e.g., Near Central Bus Stand"/>
                    <form:errors path="landmark" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Issue Description <span class="text-danger">*</span></label>
                    <form:textarea path="description" cssClass="form-control" rows="4" maxlength="2000"
                                   placeholder="Describe the civic issue in detail..."/>
                    <form:errors path="description" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Initial Photo (Optional)</label>
                    <input type="file" name="photo" class="form-control" accept="image/jpeg, image/png"/>
                </div>
                <button type="submit" class="btn btn-primary w-100">Submit Complaint</button>
            </form:form>
        </div>
    </div>
</div>
</body>
</html>