<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Municipal Portal - Login</title></head>
<body>
<h2>Municipal Civic Issue Portal — Login</h2>
<c:if test="${param.error != null}"><p style="color:red;">Invalid email or password.</p></c:if>
<c:if test="${param.logout != null}"><p style="color:green;">Logged out successfully.</p></c:if>
<c:if test="${param.registered != null}"><p style="color:green;">Registration successful! Please log in.</p></c:if>

<form method="post" action="/login">
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <label>Email: <input type="email" name="username" required/></label><br/><br/>
    <label>Password: <input type="password" name="password" required/></label><br/><br/>
    <button type="submit">Login</button>
</form>
<p>New citizen? <a href="/register">Register here</a></p>
</body>
</html>