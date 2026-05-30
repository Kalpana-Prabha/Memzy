<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Log in — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<div class="container auth-box">
    <div class="card">
        <h2 style="margin-bottom:1rem;">Welcome back</h2>
        <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group"><label>Username or Email</label><input name="username" required></div>
            <div class="form-group"><label>Password</label><input type="password" name="password" required></div>
            <button class="btn" type="submit">Log in</button>
        </form>
        <p style="margin-top:1rem;color:var(--muted);">No account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
    </div>
</div>
</body>
</html>
