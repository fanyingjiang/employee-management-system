package com.ems.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 员工列表：从内存缓存（ArrayList）取数据渲染表格。
 */
@WebServlet("/employee/list")
public class EmployeeListServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("employees", employeeService().listAll());
        req.setAttribute("backupMode", employeeService().isBackupMode());
        forward(req, resp, "list.jsp");
    }
}
