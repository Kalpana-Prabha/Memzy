<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Create Meme — Memzy" scope="request"/>
<%@ include file="includes/header.jsp" %>
<%@ include file="includes/nav.jsp" %>
<div class="container">
    <h2 style="margin-bottom:1rem;">Meme Editor</h2>
    <c:if test="${not empty error}"><div class="alert alert-error">${error}</div></c:if>
    <c:if test="${empty templates}">
        <div class="card"><p>No templates yet. <a href="${pageContext.request.contextPath}/app/templates">Upload one</a> first.</p></div>
    </c:if>
    <c:if test="${not empty templates}">
        <div class="editor-layout">
            <div class="card">
                <h3>Preview</h3>
                <img id="previewImg" src="" alt="Template preview" style="width:100%;max-width:420px;border-radius:8px;display:none;">
                <p id="previewHint" style="color:var(--muted);">Select a template below.</p>
            </div>
            <div class="card">
                <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/app/memes/create">
                    <input type="hidden" name="parentMemeId" value="${remixMeme != null ? remixMeme.id : ''}">
                    <div class="form-group">
                        <label>Template *</label>
                        <select name="templateId" id="templateId" required>
                            <option value="">-- Choose template --</option>
                            <c:forEach var="t" items="${templates}">
                                <option value="${t.id}" data-src="${pageContext.request.contextPath}/uploads/templates/${t.filename}">${t.title}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group"><label>Top text</label><input name="topText" maxlength="200"></div>
                    <div class="form-group"><label>Bottom text</label><input name="bottomText" maxlength="200"></div>
                    <div class="form-group"><label>Caption</label><textarea name="caption" rows="2" maxlength="500"></textarea></div>
                    <button class="btn" type="submit">Post meme</button>
                </form>
            </div>
        </div>
    </c:if>
</div>
<script>
(function(){
    const s=document.getElementById('templateId'),img=document.getElementById('previewImg'),h=document.getElementById('previewHint');
    if(!s)return;
    function u(){const o=s.options[s.selectedIndex],src=o&&o.dataset?o.dataset.src:'';if(src){img.src=src;img.style.display='block';if(h)h.style.display='none';}else{img.style.display='none';if(h)h.style.display='block';}}
    s.addEventListener('change',u);u();
})();
</script>
</body>
</html>
