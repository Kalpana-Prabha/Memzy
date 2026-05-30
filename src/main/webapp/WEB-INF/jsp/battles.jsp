<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Campus Battles — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2>Campus Meme Battles</h2>
    <p style="color:var(--muted);margin-bottom:1rem;">Weekly contests for <span class="badge">${campusDomain}</span></p>
    <div class="card" style="margin-bottom:1rem;">
        <form method="post" action="${pageContext.request.contextPath}/app/battles">
            <input type="hidden" name="action" value="create">
            <div class="form-group"><label>Title</label><input name="title" required placeholder="Midterm Madness"></div>
            <div class="form-group"><label>Theme</label><input name="theme" required placeholder="Best finals meme"></div>
            <div class="form-group"><label>Duration (days)</label><select name="durationDays"><option value="3">3</option><option value="7" selected>7</option><option value="14">14</option></select></div>
            <button class="btn" type="submit">Create battle</button>
        </form>
    </div>
    <c:forEach var="b" items="${battles}">
        <div class="card">
            <h3>${b.title} <span class="badge">${b.status}</span></h3>
            <p style="color:var(--muted);">${b.theme}</p>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/app/battles/${b.id}">View</a>
        </div>
    </c:forEach>
</div>
</body>
</html>
