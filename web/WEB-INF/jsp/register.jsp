<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>注册 - 员工信息管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="auth-body">
<div class="card auth-card">
    <h3>注册新用户</h3>
    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/register" method="post">
        <label>用户名（3 ~ 30 个字符）</label>
        <input type="text" name="username" required maxlength="30">
        <label>密码（至少 6 位）</label>
        <input type="password" name="password" required minlength="6">
        <label>确认密码</label>
        <input type="password" name="confirm" required minlength="6">
        <label>绑定工号（选填，用于登录后查看本人信息）</label>
        <input type="text" name="empNo" maxlength="20">
        <button type="submit" class="btn btn-primary">注册</button>
    </form>
    <p class="auth-foot">已有账号？<a href="${pageContext.request.contextPath}/login">去登录</a></p>
</div>
</body>
</html>
