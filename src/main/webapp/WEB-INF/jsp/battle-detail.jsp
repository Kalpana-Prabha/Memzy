<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${battle.title} — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <a href="${pageContext.request.contextPath}/app/battles">← All battles</a>
    <h2 style="margin:1rem 0;">${battle.title} <span class="badge">${battle.status}</span></h2>
    <p style="color:var(--muted);margin-bottom:1rem;">${battle.theme}</p>
    <div class="battle-leaderboard">
        <c:forEach var="e" items="${battle.entries}" varStatus="st">
            <div class="card battle-entry">
                <strong>#${st.index + 1}</strong>
                <img src="${pageContext.request.contextPath}/uploads/memes/${e.imageFilename}" alt="entry">
                <div><p>@${e.username}</p><p><strong>${e.voteCount} votes</strong></p>
                <c:if test="${battle.status == 'ACTIVE' && !e.votedByCurrentUser}">
                    <form method="post" action="${pageContext.request.contextPath}/app/battles">
                        <input type="hidden" name="action" value="vote">
                        <input type="hidden" name="battleId" value="${battle.id}">
                        <input type="hidden" name="entryId" value="${e.id}">
                        <button class="btn" type="submit">Vote</button>
                    </form>
                </c:if></div>
            </div>
        </c:forEach>
    </div>
    <div class="card" style="margin-top:1rem;">
        <h3>Enter battle</h3>
        <form method="post" action="${pageContext.request.contextPath}/app/battles">
            <input type="hidden" name="action" value="enter">
            <input type="hidden" name="battleId" value="${battle.id}">
            <div class="form-group"><label>Meme ID</label><input name="memeId" type="number" required></div>
            <button class="btn" type="submit">Enter</button>
        </form>
    </div>
</div>
</body>
</html>
