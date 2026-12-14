<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-5" style="max-width: 450px;">
    <div class="card shadow-sm">
        <div class="card-header bg-dark text-white fw-bold">Municipal Portal Login</div>
        <div class="card-body">
            <c:if test="${param.error != null}">
                <div class="alert alert-danger">Invalid Email ID or Password.</div>
            </c:if>
            <c:if test="${param.logout != null}">
                <div class="alert alert-info">You have been logged out.</div>
            </c:if>
            <c:if test="${not empty success}">
                <div class="alert alert-success">${success}</div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login" novalidate class="needs-validation" id="loginForm">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Email ID <span class="text-danger">*</span></label>
                    <input type="email" name="username" class="form-control"
                           pattern="^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$"
                           placeholder="name@example.com" required/>
                    <div class="invalid-feedback">Please enter a valid Email ID.</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Password <span class="text-danger">*</span></label>
                    <input type="password" name="password" class="form-control"
                           minlength="8" placeholder="Enter your password" required/>
                    <div class="invalid-feedback">Password is required.</div>
                </div>

                <button type="submit" class="btn btn-primary w-100">Login</button>
            </form>

            <div class="mt-3 text-center">
                New login? <a href="${pageContext.request.contextPath}/register">Register here</a>
            </div>
        </div>
    </div>
</div>

<script>
    (() => {
        const form = document.getElementById('loginForm');
        form.addEventListener('submit', event => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    })();
</script>
</body>
</html>