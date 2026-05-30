<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<div class="container auth-box">
    <div class="card">
        <h2 style="margin-bottom:1rem;">Join Memzy</h2>
        <p style="color:var(--muted);margin-bottom:1rem;">Use your college <strong>.edu</strong> email.</p>
        <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="form-group"><label>Display name</label><input name="displayName" required maxlength="80"></div>
            <div class="form-group"><label>Username</label><input name="username" required minlength="3" maxlength="50"></div>
            <div class="form-group"><label>College email (.edu)</label><input type="email" name="email" required placeholder="you@university.edu"></div>
            <div class="form-group"><label>Password (8+ chars)</label><input type="password" name="password" required minlength="8"></div>
            <button class="btn" type="submit">Create account</button>
        </form>
        <p style="margin-top:1rem;color:var(--muted);">Already have an account? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
    </div>
</div>
</body>
</html>
