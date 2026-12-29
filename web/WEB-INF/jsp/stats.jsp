<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>工资统计</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="navbar">
    <span class="brand">员工信息管理系统</span>
    <a href="${pageContext.request.contextPath}/employee/list">员工列表</a>
    <a href="${pageContext.request.contextPath}/stats">工资统计</a>
    <a href="${pageContext.request.contextPath}/logout">退出</a>
</div>
<div class="container">
    <h2>工资统计（多态调用 SalaryCalculable.calcSalary()）</h2>
    <div class="cards">
        <div class="card mini"><h4>总人数</h4><p>${stats.headCount}</p></div>
        <div class="card mini"><h4>全职</h4><p>${stats.fullTimeCount}</p></div>
        <div class="card mini"><h4>兼职</h4><p>${stats.partTimeCount}</p></div>
        <div class="card mini"><h4>试用期</h4><p>${stats.probationCount}</p></div>
        <div class="card mini"><h4>已转正</h4><p>${stats.regularCount}</p></div>
        <div class="card mini"><h4>总工资</h4><p>${String.format('%.2f', stats.totalSalary)} 元</p></div>
        <div class="card mini"><h4>人均工资</h4><p>${String.format('%.2f', stats.avgSalary)} 元</p></div>
    </div>

    <h3>部门人数</h3>
    <table>
        <thead><tr><th>部门</th><th>人数</th></tr></thead>
        <tbody>
        <c:forEach var="entry" items="${stats.deptCount}">
            <tr><td>${entry.key}</td><td>${entry.value}</td></tr>
        </c:forEach>
        </tbody>
    </table>

    <h3>员工工资明细（按 SalaryCalculable 接口多态计算）</h3>
    <table>
        <thead><tr><th>工号</th><th>姓名</th><th>类型</th><th>计算方式</th><th>当月工资</th></tr></thead>
        <tbody>
        <c:forEach var="r" items="${stats.rows}">
            <tr>
                <td>${r.empNo}</td>
                <td>${r.name}</td>
                <td>${r.typeName}</td>
                <td>${r.salaryText}</td>
                <td>${String.format('%.2f', r.salary)} 元</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
