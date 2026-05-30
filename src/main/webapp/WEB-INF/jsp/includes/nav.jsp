<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="nav">
    <a class="logo" href="${pageContext.request.contextPath}/app/feed">Memzy</a>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/app/feed">Feed</a>
        <a href="${pageContext.request.contextPath}/app/explore">Campus</a>
        <a href="${pageContext.request.contextPath}/app/memes/create">Create</a>
        <a href="${pageContext.request.contextPath}/app/templates">Templates</a>
        <a href="${pageContext.request.contextPath}/app/battles">Battles</a>
        <a href="${pageContext.request.contextPath}/app/friends">Friends</a>
        <span class="badge">${sessionScope.campusDomain}</span>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</nav>
