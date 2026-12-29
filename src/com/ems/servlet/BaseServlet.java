package com.ems.servlet;

import com.ems.entity.Employee;
import com.ems.entity.FullTimeEmployee;
import com.ems.entity.PartTimeEmployee;
import com.ems.entity.User;
import com.ems.exception.BusinessException;
import com.ems.service.EmployeeService;
import com.ems.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Servlet 基类：抽取公共能力（转发、取服务、取当前用户、表单解析），
 * 各功能 Servlet 继承它，避免重复代码（继承的又一处应用）。
 */
public abstract class BaseServlet extends HttpServlet {

    protected EmployeeService employeeService() {
        return (EmployeeService) getServletContext().getAttribute("employeeService");
    }

    protected UserService userService() {
        return (UserService) getServletContext().getAttribute("userService");
    }

    protected User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("user");
    }

    /** 统一转发到 WEB-INF/jsp 下的页面（JSP 不允许浏览器直连） */
    protected void forward(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(req, resp);
    }

    /** 业务失败：带上错误信息转发到指定页面 */
    protected void fail(HttpServletRequest req, HttpServletResponse resp, String jsp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        forward(req, resp, jsp);
    }

    protected boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * 表单 -> 员工对象：按 emp_type 构建对应子类。
     * 数字/日期格式错误统一转成 BusinessException，走同一条异常展示链路。
     */
    protected Employee buildEmployeeFromRequest(HttpServletRequest req) throws BusinessException {
        String empNo = req.getParameter("empNo");
        String name = req.getParameter("name");
        String gender = req.getParameter("gender");
        String phone = req.getParameter("phone");
        String deptIdStr = req.getParameter("deptId");
        String empType = req.getParameter("empType");
        String hireDateStr = req.getParameter("hireDate");
        String status = req.getParameter("status");

        if (blank(empNo) || blank(name)) {
            throw new BusinessException("工号和姓名不能为空");
        }
        Employee e;
        try {
            if ("parttime".equals(empType)) {
                PartTimeEmployee p = new PartTimeEmployee();
                p.setHourlyRate(Double.parseDouble(req.getParameter("hourlyRate")));
                p.setWorkHours(Integer.parseInt(req.getParameter("workHours")));
                e = p;
            } else {
                FullTimeEmployee f = new FullTimeEmployee();
                f.setBaseSalary(Double.parseDouble(req.getParameter("baseSalary")));
                e = f;
            }
        } catch (NumberFormatException ex) {
            throw new BusinessException("工资/工时必须填数字", ex);
        }
        e.setEmpNo(empNo.trim());
        e.setName(name.trim());
        e.setGender(blank(gender) ? "M" : gender);
        e.setPhone(phone);
        if (!blank(deptIdStr)) {
            try {
                e.setDeptId(Integer.parseInt(deptIdStr));
            } catch (NumberFormatException ex) {
                throw new BusinessException("部门参数非法", ex);
            }
        }
        try {
            e.setHireDate(LocalDate.parse(hireDateStr));
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new BusinessException("入职日期格式应为 yyyy-MM-dd", ex);
        }
        e.setStatus(blank(status) ? "probation" : status);
        return e;
    }
}
