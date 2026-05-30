<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="returnUrl" value="${pageContext.request.contextPath}${pageContext.request.servletPath}${pageContext.request.pathInfo != null ? pageContext.request.pathInfo : ''}"/>
<div class="card meme-card">
    <div class="meme-meta">
        <strong>@${meme.authorUsername}</strong>
        <span>${meme.createdAt}</span>
    </div>
    <c:if test="${not empty meme.caption}">
        <p style="margin-bottom:0.75rem;">${fn:escapeXml(meme.caption)}</p>
    </c:if>
    <a href="${pageContext.request.contextPath}/app/meme?id=${meme.id}">
        <img src="${pageContext.request.contextPath}/uploads/memes/${meme.imageFilename}" alt="meme"
             style="max-width:100%;border-radius:8px;" onerror="this.alt='Image missing — restart server after code update'">
    </a>
    <c:if test="${not empty meme.parentMemeId}">
        <p class="remix-chain">Remix of @${meme.parentAuthorUsername}'s meme</p>
    </c:if>
    <div class="reactions">
        <c:forEach var="rtype" items="${['FIRE','SKULL','LAUGH','CAP']}">
            <form method="post" action="${pageContext.request.contextPath}/app/reactions" style="display:inline;">
                <input type="hidden" name="memeId" value="${meme.id}">
                <input type="hidden" name="type" value="${rtype}">
                <input type="hidden" name="redirect" value="${returnUrl}">
                <button type="submit" class="reaction-btn ${meme.isUserReaction(rtype) ? 'active' : ''}">
                    <c:choose>
                        <c:when test="${rtype == 'FIRE'}">&#128293;</c:when>
                        <c:when test="${rtype == 'SKULL'}">&#128128;</c:when>
                        <c:when test="${rtype == 'LAUGH'}">&#128514;</c:when>
                        <c:otherwise>&#129506;</c:otherwise>
                    </c:choose>
                    ${meme.getReactionCount(rtype)}
                </button>
            </form>
        </c:forEach>
        <a href="${pageContext.request.contextPath}/app/meme?id=${meme.id}#comments" class="reaction-btn">
            Comments (${meme.commentCount})
        </a>
        <a href="${pageContext.request.contextPath}/app/memes/create?remixMemeId=${meme.id}" class="reaction-btn">Remix</a>
    </div>
</div>
