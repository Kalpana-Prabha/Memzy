<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Friends Feed — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2 style="margin-bottom:1rem;">Friends Feed</h2>
    <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
    <c:if test="${empty memes}">
        <div class="card"><p>Your feed is empty. <a href="${pageContext.request.contextPath}/app/friends">Add friends</a> or
        <a href="${pageContext.request.contextPath}/app/memes/create">post your first meme</a>.</p></div>
    </c:if>
    <c:forEach var="meme" items="${memes}">
        <c:set var="meme" value="${meme}" scope="request"/>
        <%@ include file="includes/meme-card.jsp" %>
    </c:forEach>
</div>
</body>
</html>
