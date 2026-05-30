<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Meme — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <c:set var="meme" value="${meme}" scope="request"/>
    <%@ include file="includes/meme-card.jsp" %>
    <div class="card" id="comments">
        <h3 style="margin-bottom:1rem;">Comments</h3>
        <form method="post" action="${pageContext.request.contextPath}/app/comments">
            <input type="hidden" name="memeId" value="${meme.id}">
            <div class="form-group"><textarea name="body" rows="2" maxlength="500" required placeholder="Add a comment..."></textarea></div>
            <button class="btn" type="submit">Comment</button>
        </form>
        <c:forEach var="c" items="${comments}">
            <div style="margin-top:1rem;padding-top:1rem;border-top:1px solid var(--border);">
                <strong>@${c.authorUsername}</strong>
                <span style="color:var(--muted);font-size:0.85rem;"> ${c.createdAt}</span>
                <p>${fn:escapeXml(c.body)}</p>
            </div>
        </c:forEach>
    </div>
</div>
</body>
</html>
