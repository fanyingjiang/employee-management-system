<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title><c:choose><c:when test="${mode == 'edit'}">编辑员工</c:when><c:otherwise>新增员工</c:otherwise></c:choose></title>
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
    <div class="card form-card">
        <h3><c:choose><c:when test="${mode == 'edit'}">编辑员工</c:when><c:otherwise>新增员工</c:otherwise></c:choose></h3>
        <c:if test="${not empty error}">
            <div class="alert error">${error}</div>
        </c:if>
        <form action="${pageContext.request.contextPath}/employee/<c:choose><c:when test="${mode == 'edit'}">edit</c:when><c:otherwise>add</c:otherwise></c:choose>"
              method="post" id="empForm">
            <label>工号</label>
            <input type="text" name="empNo" required maxlength="20"
                   value="${mode == 'edit' ? employee.empNo : param.empNo}"
                   ${mode == 'edit' ? 'readonly' : ''}>

            <label>姓名</label>
            <input type="text" name="name" required maxlength="30"
                   value="${mode == 'edit' ? employee.name : param.name}">

            <label>性别</label>
            <select name="gender">
                <option value="M" ${ (mode=='edit' ? employee.gender : param.gender)=='M' ? 'selected' : '' }>男</option>
                <option value="F" ${ (mode=='edit' ? employee.gender : param.gender)=='F' ? 'selected' : '' }>女</option>
            </select>

            <label>电话</label>
            <input type="text" name="phone" maxlength="20"
                   value="${mode == 'edit' ? employee.phone : param.phone}">

            <label>部门</label>
            <select name="deptId">
                <option value="">（无部门）</option>
                <c:forEach var="d" items="${depts}">
                    <option value="${d.id}"
                        ${ (mode=='edit' ? employee.deptId : param.deptId) == d.id ? 'selected' : '' }>
                        ${d.name}
                    </option>
                </c:forEach>
            </select>

            <label>员工类型</label>
            <select name="empType" id="empType" onchange="toggleSalary()">
                <option value="fulltime" ${ (mode=='edit' ? employee.empType : param.empType)=='fulltime' ? 'selected' : '' }>全职</option>
                <option value="parttime" ${ (mode=='edit' ? employee.empType : param.empType)=='parttime' ? 'selected' : '' }>兼职</option>
            </select>

            <div id="fulltimeFields">
                <label>月薪（元）</label>
                <input type="number" name="baseSalary" step="0.01" min="0"
                       value="${mode == 'edit' ? (employee['class'].simpleName == 'FullTimeEmployee' ? employee.baseSalary : '') : param.baseSalary}">
            </div>
            <div id="parttimeFields" style="display:none;">
                <label>时薪（元/小时）</label>
                <input type="number" name="hourlyRate" step="0.01" min="0"
                       value="${mode == 'edit' ? (employee['class'].simpleName == 'PartTimeEmployee' ? employee.hourlyRate : '') : param.hourlyRate}">
                <label>当月工时（小时）</label>
                <input type="number" name="workHours" min="0"
                       value="${mode == 'edit' ? (employee['class'].simpleName == 'PartTimeEmployee' ? employee.workHours : '') : param.workHours}">
            </div>

            <label>入职日期</label>
            <input type="date" name="hireDate" required
                   value="${mode == 'edit' ? employee.hireDate : param.hireDate}">

            <label>状态</label>
            <select name="status">
                <option value="probation" ${ (mode=='edit' ? employee.status : param.status)=='probation' ? 'selected' : '' }>试用期</option>
                <option value="regular"  ${ (mode=='edit' ? employee.status : param.status)=='regular'  ? 'selected' : '' }>已转正</option>
            </select>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/employee/list" class="btn">取消</a>
            </div>
        </form>
    </div>
</div>
<script>
    function toggleSalary() {
        var type = document.getElementById('empType').value;
        document.getElementById('fulltimeFields').style.display = (type === 'fulltime') ? 'block' : 'none';
        document.getElementById('parttimeFields').style.display = (type === 'parttime') ? 'block' : 'none';
    }
    toggleSalary();
</script>
</body>
</html>
