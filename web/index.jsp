<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 根路径直接跳到登录页（LoginFilter 对 "/" 放行）
    response.sendRedirect(request.getContextPath() + "/login");
%>
