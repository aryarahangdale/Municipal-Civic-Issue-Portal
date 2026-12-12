<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Municipal Portal - Register</title></head>
<body>
<h2>Citizen Registration</h2>
<c:if test="${not empty error}"><p style="color:red;">${error}</p></c:if>

<form method="post" action="/register">
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <label>Full Name: <input type="text" name="fullName" required/></label><br/><br/>
    <label>Email: <input type="email" name="email" required/></label><br/><br/>
    <label>Phone: <input type="text" name="phone"/></label><br/><br/>
    <label>Password: <input type="password" name="password" required/></label><br/><br/>
    <button type="submit">Register</button>
</form>
<p>Already have an account? <a href="/login">Login</a></p>
</body>
</html>