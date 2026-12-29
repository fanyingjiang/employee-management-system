<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 员工信息管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="auth-body">
<div class="card auth-card">
    <h2>员工信息管理系统</h2>
    <h3>登录</h3>
    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
    <c:if test="${not empty msg}">
        <div class="alert success">${msg}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <label>用户名</label>
        <input type="text" name="username" required maxlength="30">
        <label>密码</label>
        <input type="password" name="password" required>
        <button type="submit" class="btn btn-primary">登录</button>
    </form>
    <p class="auth-foot">还没有账号？<a href="${pageContext.request.contextPath}/register">立即注册</a></p>
</div>
</body>
</html>
