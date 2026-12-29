package com.ems.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 搜索：按工号/姓名模糊匹配内存缓存，复用列表页展示。
 */
@WebServlet("/employee/search")
public class EmployeeSearchServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        req.setAttribute("employees", employeeService().search(keyword));
        req.setAttribute("keyword", keyword);
        req.setAttribute("backupMode", employeeService().isBackupMode());
        forward(req, resp, "list.jsp");
    }
}
