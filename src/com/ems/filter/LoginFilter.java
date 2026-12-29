package com.ems.filter;

import com.ems.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录与权限过滤器：
 * 1. 白名单（登录/注册/静态资源/首页）直接放行；
 * 2. Session 中没有 user -> 重定向登录页；
 * 3. 管理路径（/employee/*、/stats）要求 admin 角色，
 *    普通用户修改 URL 越权访问会被拦下。
 */
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (path.equals("/") || path.equals("/index.jsp")
                || path.equals("/login") || path.equals("/register")
                || path.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        boolean adminArea = path.startsWith("/employee/") || path.equals("/stats");
        if (adminArea && !user.isAdmin()) {
            req.setAttribute("error", "无权访问：该功能需要管理员权限（当前角色：" + user.getRole() + "）");
            req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
            return;
        }

        chain.doFilter(request, response);
    }
}
