<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Memzy — College Memes" scope="request"/>
<%@ include file="includes/header.jsp" %>

<section class="hero container">
    <h1>Memzy</h1>
    <p>The meme-only social network for your campus. Every post starts from a template in the global library.</p>
    <div style="display:flex;gap:1rem;justify-content:center;flex-wrap:wrap;">
        <a class="btn" href="${pageContext.request.contextPath}/register">Join with .edu email</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Log in</a>
    </div>
    <div class="feature-list">
        <div class="card"><h3>Template-only posts</h3><p>Create memes from the library or upload new templates.</p></div>
        <div class="card"><h3>Friends feed</h3><p>See memes from people you know on campus.</p></div>
        <div class="card"><h3>Campus Meme Battles</h3><p>Weekly themed contests — vote for the funniest meme.</p></div>
        <div class="card"><h3>Remix chains</h3><p>Remix a friend's meme and build a visible lineage.</p></div>
    </div>
</section>
</body>
</html>
