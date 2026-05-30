<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.jsp" %>
<div class="container" style="padding:3rem 1rem;text-align:center;">
    <h1>404</h1>
    <p style="color:var(--muted);">Page not found.</p>
    <p style="color:var(--muted);margin:1rem 0;">Use <a href="${pageContext.request.contextPath}/app/feed">Feed</a> or
        <a href="${pageContext.request.contextPath}/app/memes/create">Create</a> — not WEB-INF URLs.</p>
    <a class="btn" href="${pageContext.request.contextPath}/app/feed">Go to Feed</a>
</div>
</body>
</html>
