<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>员工列表</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="navbar">
    <span class="brand">员工信息管理系统</span>
    <span>管理员：${user.username}</span>
    <a href="${pageContext.request.contextPath}/employee/list">员工列表</a>
    <a href="${pageContext.request.contextPath}/stats">工资统计</a>
    <a href="${pageContext.request.contextPath}/logout">退出</a>
</div>
<div class="container">
    <c:if test="${backupMode}">
        <div class="alert warn">当前为只读备份模式（数据库不可用），修改操作可能失败。</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
    <div class="toolbar">
        <form action="${pageContext.request.contextPath}/employee/search" method="get" class="inline">
            <input type="text" name="keyword" placeholder="按工号或姓名搜索" value="${keyword}">
            <button type="submit" class="btn">搜索</button>
        </form>
        <a href="${pageContext.request.contextPath}/employee/add" class="btn btn-primary">新增员工</a>
    </div>

    <table>
        <thead>
        <tr>
            <th>工号</th><th>姓名</th><th>性别</th><th>类型</th>
            <th>部门</th><th>入职日期</th><th>状态</th><th>工资说明</th><th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty employees}">
                <tr><td colspan="9" class="center">暂无数据</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="e" items="${employees}">
                    <tr>
                        <td>${e.empNo}</td>
                        <td>${e.name}</td>
                        <td>${e.gender == 'M' ? '男' : '女'}</td>
                        <td>${e.typeName}</td>
                        <td>${e.deptName == null ? '-' : e.deptName}</td>
                        <td>${e.hireDate}</td>
                        <td><span class="tag ${e.status}">${e.statusName}</span></td>
                        <td>${e.salaryText}</td>
                        <td class="actions">
                            <a href="${pageContext.request.contextPath}/employee/edit?empNo=${e.empNo}" class="btn btn-sm">编辑</a>
                            <form action="${pageContext.request.contextPath}/employee/delete" method="post" class="inline"
                                  onsubmit="return confirm('确认删除员工 ${e.empNo} (${e.name}) ？');">
                                <input type="hidden" name="empNo" value="${e.empNo}">
                                <button type="submit" class="btn btn-sm btn-danger">删除</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
    <p class="hint">共 ${employees.size()} 人</p>
</div>
</body>
</html>
