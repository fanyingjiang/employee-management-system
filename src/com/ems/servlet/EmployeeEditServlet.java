package com.ems.servlet;

import com.ems.entity.Employee;
import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 修改员工：GET 按工号查出来回填表单，POST 更新。
 */
@WebServlet("/employee/edit")
public class EmployeeEditServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String empNo = req.getParameter("empNo");
        try {
            req.setAttribute("employee", employeeService().getByNo(empNo));
            req.setAttribute("depts", employeeService().listDepts());
            req.setAttribute("mode", "edit");
            forward(req, resp, "form.jsp");
        } catch (BusinessException e) {
            fail(req, resp, "error.jsp", e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Employee e = buildEmployeeFromRequest(req);
            employeeService().update(e);
            resp.sendRedirect(req.getContextPath() + "/employee/list");
        } catch (BusinessException ex) {
            try {
                req.setAttribute("employee", employeeService().getByNo(req.getParameter("empNo")));
                req.setAttribute("depts", employeeService().listDepts());
            } catch (BusinessException ignore) {
                // 回显失败不影响错误提示
            }
            req.setAttribute("mode", "edit");
            fail(req, resp, "form.jsp", ex.getMessage());
        }
    }
}
