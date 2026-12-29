<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的信息</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="navbar">
    <span class="brand">员工信息管理系统</span>
    <span>当前用户：${user.username}</span>
    <a href="${pageContext.request.contextPath}/my">我的信息</a>
    <a href="${pageContext.request.contextPath}/logout">退出</a>
</div>
<div class="container">
    <c:if test="${not empty hint}">
        <div class="alert warn">${hint}</div>
    </c:if>
    <c:if test="${not empty employee}">
        <div class="card form-card">
            <h3>我的员工信息</h3>
            <table class="detail-table">
                <tr><th>工号</th><td>${employee.empNo}</td></tr>
                <tr><th>姓名</th><td>${employee.name}</td></tr>
                <tr><th>性别</th><td>${employee.gender == 'M' ? '男' : '女'}</td></tr>
                <tr><th>电话</th><td>${employee.phone}</td></tr>
                <tr><th>部门</th><td>${employee.deptName == null ? '-' : employee.deptName}</td></tr>
                <tr><th>类型</th><td>${employee.typeName}</td></tr>
                <tr><th>工资说明</th><td>${employee.salaryText}</td></tr>
                <tr><th>入职日期</th><td>${employee.hireDate}</td></tr>
                <tr><th>状态</th><td>${employee.statusName}</td></tr>
            </table>
        </div>
    </c:if>
</div>
</body>
</html>
