<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Templates — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2>Template Library</h2>
    <div class="card" style="margin:1rem 0;">
        <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/app/templates">
            <div class="form-group"><label>Title</label><input name="title" required></div>
            <div class="form-group"><label>Tags</label><input name="tags"></div>
            <div class="form-group"><label>Image</label><input type="file" name="templateImage" accept="image/*" required></div>
            <button class="btn" type="submit">Upload</button>
        </form>
    </div>
    <div class="template-grid">
        <c:forEach var="t" items="${templates}">
            <a class="template-thumb" href="${pageContext.request.contextPath}/app/memes/create?templateId=${t.id}">
                <img src="${pageContext.request.contextPath}/uploads/templates/${t.filename}" alt="${t.title}">
                <div style="padding:0.35rem;font-size:0.8rem;">${t.title}</div>
            </a>
        </c:forEach>
    </div>
</div>
</body>
</html>
