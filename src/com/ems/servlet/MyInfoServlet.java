package com.ems.servlet;

import com.ems.entity.User;
import com.ems.exception.BusinessException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 普通用户首页：查看本人绑定的员工信息。
 */
@WebServlet("/my")
public class MyInfoServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user.getEmpNo() == null || user.getEmpNo().trim().isEmpty()) {
            req.setAttribute("hint", "当前账号未绑定工号，请联系管理员在数据库中绑定后查看本人信息。");
        } else {
            try {
                req.setAttribute("employee", employeeService().getByNo(user.getEmpNo()));
            } catch (BusinessException e) {
                req.setAttribute("hint", "绑定的工号 " + user.getEmpNo() + " 不存在：" + e.getMessage());
            }
        }
        forward(req, resp, "my.jsp");
    }
}
