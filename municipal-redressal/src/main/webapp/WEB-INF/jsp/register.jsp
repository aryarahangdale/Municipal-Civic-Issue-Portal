<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register - Municipal Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-5" style="max-width: 520px;">
    <div class="card shadow-sm">
        <div class="card-header bg-primary text-white fw-bold">Create Account</div>
        <div class="card-body">
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/register" novalidate class="needs-validation" id="regForm">
                <c:if test="${_csrf != null}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </c:if>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                    <input type="text" name="fullName" value="${fullName}" class="form-control"
                           minlength="3" maxlength="80" placeholder="Enter your full name" required/>
                    <div class="invalid-feedback">Full name is required (at least 3 characters).</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Email ID <span class="text-danger">*</span></label>
                    <input type="email" name="email" value="${email}" class="form-control"
                           pattern="^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$"
                           placeholder="name@example.com" required/>
                    <div class="invalid-feedback">Enter a valid Email ID (e.g., user@domain.com).</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Mobile Number (10 Digits) <span class="text-danger">*</span></label>
                    <input type="tel" name="phone" value="${phone}" class="form-control"
                           pattern="^\d{10}$" maxlength="10" minlength="10" inputmode="numeric"
                           oninput="this.value = this.value.replace(/[^0-9]/g, '').slice(0, 10);"
                           placeholder="9876543210" required/>
                    <div class="invalid-feedback">Mobile number must be strictly 10 digits.</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Password <span class="text-danger">*</span></label>
                    <input type="password" name="password" id="regPassword" class="form-control"
                           pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+=\-]).{8,}$"
                           placeholder="Min 8 chars: A-Z, a-z, 0-9, special char" required/>
                    <div class="form-text">Must contain at least 8 characters, 1 uppercase, 1 lowercase, 1 digit, and 1 special character.</div>
                    <div class="invalid-feedback">Password must have 8+ chars with uppercase, lowercase, number &amp; special character.</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Register As (Role) <span class="text-danger">*</span></label>
                    <select name="role" class="form-select" required>
                        <option value="">-- Select Role --</option>
                        <option value="CITIZEN" ${selectedRole == 'CITIZEN' ? 'selected' : ''}>Citizen</option>
                        <option value="ENGINEER" ${selectedRole == 'ENGINEER' ? 'selected' : ''}>Field Engineer</option>
                        <option value="SUPERVISOR" ${selectedRole == 'SUPERVISOR' ? 'selected' : ''}>Ward Supervisor</option>
                    </select>
                    <div class="invalid-feedback">Please select a role.</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold">Assigned Ward <span class="text-danger">*</span></label>
                    <select name="wardId" class="form-select" required>
                        <option value="">-- Select Ward --</option>
                        <c:forEach var="w" items="${wards}">
                            <option value="${w.id}" ${selectedWardId == w.id ? 'selected' : ''}>${w.wardCode} - ${w.zoneName}</option>
                        </c:forEach>
                    </select>
                    <div class="invalid-feedback">Please select an assigned ward.</div>
                </div>

                <button type="submit" class="btn btn-primary w-100">Register</button>
            </form>

            <div class="mt-3 text-center">
                Already have an account? <a href="${pageContext.request.contextPath}/login">Login here</a>
            </div>
        </div>
    </div>
</div>

<script>
    (() => {
        const form = document.getElementById('regForm');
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