<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Friends — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2 style="margin-bottom:1rem;">Friends</h2>
    <div class="card">
        <h3>Add friend</h3>
        <form method="post" action="${pageContext.request.contextPath}/app/friends">
            <input type="hidden" name="action" value="request">
            <div class="form-group"><label>Username</label><input name="username" required></div>
            <button class="btn" type="submit">Send request</button>
        </form>
        <form method="get" style="margin-top:1rem;">
            <div class="form-group"><label>Search campus users</label><input name="q" value="${param.q}"></div>
        </form>
        <c:forEach var="u" items="${searchResults}"><p style="margin-top:0.5rem;">@${u.username} — ${u.displayName}</p></c:forEach>
    </div>
    <div class="card">
        <h3>Pending requests</h3>
        <c:forEach var="f" items="${pending}">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.75rem;">
                <span>@${f.requesterUsername}</span>
                <div style="display:flex;gap:0.5rem;">
                    <form method="post" action="${pageContext.request.contextPath}/app/friends"><input type="hidden" name="action" value="accept"><input type="hidden" name="friendshipId" value="${f.id}"><button class="btn" type="submit">Accept</button></form>
                    <form method="post" action="${pageContext.request.contextPath}/app/friends"><input type="hidden" name="action" value="decline"><input type="hidden" name="friendshipId" value="${f.id}"><button class="btn btn-secondary" type="submit">Decline</button></form>
                </div>
            </div>
        </c:forEach>
    </div>
</div>
</body>
</html>
