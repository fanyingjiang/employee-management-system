package com.ems.servlet;

import com.ems.entity.User;
import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录：GET 展示登录页，POST 校验账号密码。
 * 成功后把 User 放进 Session（服务器端会话），按角色跳不同首页。
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (currentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/employee/list");
            return;
        }
        forward(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        try {
            User user = userService().login(username, password);
            req.getSession().setAttribute("user", user);
            if (user.isAdmin()) {
                resp.sendRedirect(req.getContextPath() + "/employee/list");
            } else {
                resp.sendRedirect(req.getContextPath() + "/my");
            }
        } catch (BusinessException e) {
            fail(req, resp, "login.jsp", e.getMessage());
        }
    }
}
