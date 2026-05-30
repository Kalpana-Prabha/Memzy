<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Campus Trending — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2 style="margin-bottom:0.5rem;">Campus Trending</h2>
    <p style="color:var(--muted);margin-bottom:1.5rem;">Top memes at <span class="badge">${campusDomain}</span></p>
    <c:forEach var="meme" items="${memes}">
        <c:set var="meme" value="${meme}" scope="request"/>
        <%@ include file="includes/meme-card.jsp" %>
    </c:forEach>
</div>
</body>
</html>
