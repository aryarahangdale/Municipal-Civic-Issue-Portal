<%@ page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Citizen Registration - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-5" style="max-width: 520px;">
    <div class="card shadow-sm">
        <div class="card-header bg-primary text-white fw-bold">Create Citizen Account</div>
        <div class="card-body">
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form:form method="post" action="${pageContext.request.contextPath}/register" modelAttribute="registerDTO">
                <div class="mb-3">
                    <label class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                    <form:input path="fullName" cssClass="form-control" placeholder="Enter your full name"/>
                    <form:errors path="fullName" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Email ID <span class="text-danger">*</span></label>
                    <form:input path="email" type="email" cssClass="form-control" placeholder="name@example.com"/>
                    <form:errors path="email" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Mobile Number (10 Digits)</label>
                    <form:input path="phone" type="tel" cssClass="form-control" maxlength="10" placeholder="9876543210"/>
                    <form:errors path="phone" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label fw-semibold">Password <span class="text-danger">*</span></label>
                    <form:password path="password" cssClass="form-control" placeholder="Minimum 6 characters"/>
                    <form:errors path="password" cssClass="text-danger small"/>
                </div>
                <button type="submit" class="btn btn-primary w-100">Register as Citizen</button>
            </form:form>
            <div class="mt-3 text-center">
                Already have an account? <a href="${pageContext.request.contextPath}/login">Login here</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>