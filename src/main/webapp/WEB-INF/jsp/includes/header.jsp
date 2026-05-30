<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'Memzy'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<c:if test="${not empty sessionScope.flashMessage}">
    <div class="container"><div class="alert alert-success">${sessionScope.flashMessage}</div></div>
    <c:remove var="flashMessage" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashError}">
    <div class="container"><div class="alert alert-error">${sessionScope.flashError}</div></div>
    <c:remove var="flashError" scope="session"/>
</c:if>
