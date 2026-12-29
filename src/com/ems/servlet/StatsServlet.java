package com.ems.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 工资统计：Service 里用 SalaryCalculable 接口做多态计算，
 * 这里只负责把结果交给 stats.jsp 展示。
 */
@WebServlet("/stats")
public class StatsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("stats", employeeService().stats());
        forward(req, resp, "stats.jsp");
    }
}
