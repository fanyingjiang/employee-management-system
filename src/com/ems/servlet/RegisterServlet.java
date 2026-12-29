package com.ems.servlet;

import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 注册：GET 展示注册页，POST 创建用户。
 * 校验：两次密码一致 -> 交给 UserService 做长度/重名/加盐入库。
 */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        forward(req, resp, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");
        String empNo = req.getParameter("empNo");
        if (password == null || !password.equals(confirm)) {
            fail(req, resp, "register.jsp", "两次输入的密码不一致");
            return;
        }
        try {
            userService().register(username, password, empNo);
            req.setAttribute("msg", "注册成功，请登录");
            forward(req, resp, "login.jsp");
        } catch (BusinessException e) {
            fail(req, resp, "register.jsp", e.getMessage());
        }
    }
}
