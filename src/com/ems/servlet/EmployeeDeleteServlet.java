package com.ems.servlet;

import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 删除员工：只接受 POST（防止链接误触/爬虫 GET 删数据）。
 * Service 内部走事务：先解绑登录用户再删员工。
 */
@WebServlet("/employee/delete")
public class EmployeeDeleteServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String empNo = req.getParameter("empNo");
        try {
            employeeService().delete(empNo);
            resp.sendRedirect(req.getContextPath() + "/employee/list");
        } catch (BusinessException e) {
            req.setAttribute("employees", employeeService().listAll());
            fail(req, resp, "list.jsp", e.getMessage());
        }
    }
}
