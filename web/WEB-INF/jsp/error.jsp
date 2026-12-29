<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>提示</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="navbar">
    <span class="brand">员工信息管理系统</span>
    <a href="${pageContext.request.contextPath}/">返回首页</a>
</div>
<div class="container">
    <div class="card">
        <h3>提示</h3>
        <c:choose>
            <c:when test="${not empty error}">
                <div class="alert error">${error}</div>
            </c:when>
            <c:otherwise>
                <div class="alert error">发生了未知错误，请返回重试。</div>
            </c:otherwise>
        </c:choose>
        <p><a href="javascript:history.back()" class="btn">返回上一页</a>
            <a href="${pageContext.request.contextPath}/" class="btn btn-primary">返回首页</a></p>
    </div>
</div>
</body>
</html>
