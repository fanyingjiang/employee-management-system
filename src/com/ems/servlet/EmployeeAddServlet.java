package com.ems.servlet;

import com.ems.entity.Employee;
import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 新增员工：GET 表单页，POST 入库。
 * 工号重复等业务异常回到表单页并保留已填内容。
 */
@WebServlet("/employee/add")
public class EmployeeAddServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("depts", employeeService().listDepts());
        } catch (BusinessException e) {
            fail(req, resp, "error.jsp", e.getMessage());
            return;
        }
        req.setAttribute("mode", "add");
        forward(req, resp, "form.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Employee e = buildEmployeeFromRequest(req);
            employeeService().add(e);
            resp.sendRedirect(req.getContextPath() + "/employee/list");
        } catch (BusinessException ex) {
            try {
                req.setAttribute("depts", employeeService().listDepts());
            } catch (BusinessException ignore) {
                // 部门加载失败不影响错误提示
            }
            req.setAttribute("mode", "add");
            fail(req, resp, "form.jsp", ex.getMessage());
        }
    }
}
