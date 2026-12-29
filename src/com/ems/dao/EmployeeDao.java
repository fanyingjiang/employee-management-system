package com.ems.dao;

import com.ems.entity.Employee;
import com.ems.entity.FullTimeEmployee;
import com.ems.entity.PartTimeEmployee;
import com.ems.exception.BusinessException;
import com.ems.exception.InvalidSalaryException;
import com.ems.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 员工 DAO：JDBC + PreparedStatement。
 * 所有 SQL 用 ? 占位符预编译，防 SQL 注入；
 * 连接/语句/结果集用 try-with-resources 自动关闭；
 * SQLException 统一包装成 BusinessException 向上抛。
 */
public class EmployeeDao implements Dao<Employee> {

    private static final String SELECT_BASE =
            "SELECT e.*, d.name AS dept_name FROM employee e "
            + "LEFT JOIN dept d ON e.dept_id = d.id ";

    @Override
    public int insert(Employee e) throws BusinessException {
        String sql = "INSERT INTO employee(emp_no,name,gender,phone,dept_id,emp_type,"
                + "base_salary,hourly_rate,work_hours,hire_date,status) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getEmpNo()); // 第 1 个占位符是工号
            fillStatement(ps, e, 2);       // 其余 10 个字段从第 2 个占位符开始
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("新增员工失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int update(Employee e) throws BusinessException {
        String sql = "UPDATE employee SET name=?,gender=?,phone=?,dept_id=?,emp_type=?,"
                + "base_salary=?,hourly_rate=?,work_hours=?,hire_date=?,status=? WHERE emp_no=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, e, 1);          // SET 的 10 个字段：第 1 ~ 10 个占位符
            ps.setString(11, e.getEmpNo());  // WHERE emp_no 是第 11 个占位符
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("修改员工失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int deleteByNo(String empNo) throws BusinessException {
        String sql = "DELETE FROM employee WHERE emp_no=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, empNo);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("删除员工失败：" + ex.getMessage(), ex);
        }
    }

    /**
     * 事务删除：先解除登录用户对该工号的绑定，再删员工。
     * 两条 SQL 必须同生共死：setAutoCommit(false) + commit / rollback。
     */
    public int deleteWithUnbind(String empNo) throws BusinessException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务
            try (PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE `user` SET emp_no=NULL WHERE emp_no=?");
                 PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM employee WHERE emp_no=?")) {
                ps1.setString(1, empNo);
                ps1.executeUpdate();
                ps2.setString(1, empNo);
                int rows = ps2.executeUpdate();
                conn.commit(); // 两步都成功才提交
                return rows;
            } catch (SQLException inner) {
                conn.rollback(); // 任一步失败整体回滚
                throw inner;
            }
        } catch (SQLException ex) {
            throw new BusinessException("删除员工失败（事务已回滚）：" + ex.getMessage(), ex);
        } finally {
            // 手写 finally 关闭连接与事务
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    @Override
    public Employee findByNo(String empNo) throws BusinessException {
        String sql = SELECT_BASE + "WHERE e.emp_no=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, empNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw new BusinessException("查询员工失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Employee> findAll() throws BusinessException {
        String sql = SELECT_BASE + "ORDER BY e.emp_no";
        List<Employee> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new BusinessException("查询员工列表失败：" + ex.getMessage(), ex);
        }
    }

    /** 后台转正线程专用：只更新状态字段 */
    public int updateStatus(String empNo, String status) throws BusinessException {
        String sql = "UPDATE employee SET status=? WHERE emp_no=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, empNo);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("更新员工状态失败：" + ex.getMessage(), ex);
        }
    }

    /**
     * insert/update 共用的参数填充，避免重复代码。
     * start 是工号之后第一个字段（name）对应的占位符下标：
     * insert 的 SQL 是 emp_no 在前，所以传 2；update 的 SET 从 name 开始，所以传 1。
     */
    private void fillStatement(PreparedStatement ps, Employee e, int start) throws SQLException {
        double baseSalary = 0;
        double hourlyRate = 0;
        int workHours = 0;
        if (e instanceof FullTimeEmployee) {
            baseSalary = ((FullTimeEmployee) e).getBaseSalary();
        } else if (e instanceof PartTimeEmployee) {
            hourlyRate = ((PartTimeEmployee) e).getHourlyRate();
            workHours = ((PartTimeEmployee) e).getWorkHours();
        }
        ps.setString(start, e.getName());
        ps.setString(start + 1, e.getGender());
        ps.setString(start + 2, e.getPhone());
        if (e.getDeptId() == null) {
            ps.setNull(start + 3, java.sql.Types.INTEGER);
        } else {
            ps.setInt(start + 3, e.getDeptId());
        }
        ps.setString(start + 4, e.getEmpType());
        ps.setDouble(start + 5, baseSalary);
        ps.setDouble(start + 6, hourlyRate);
        ps.setInt(start + 7, workHours);
        ps.setDate(start + 8, Date.valueOf(e.getHireDate()));
        ps.setString(start + 9, e.getStatus());
    }

    /** 结果集 -> 实体：按 emp_type 还原成对应子类（多态对象的"重建"） */
    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee e;
        try {
            if ("parttime".equals(rs.getString("emp_type"))) {
                PartTimeEmployee p = new PartTimeEmployee();
                p.setHourlyRate(rs.getDouble("hourly_rate"));
                p.setWorkHours(rs.getInt("work_hours"));
                e = p;
            } else {
                FullTimeEmployee f = new FullTimeEmployee();
                f.setBaseSalary(rs.getDouble("base_salary"));
                e = f;
            }
        } catch (InvalidSalaryException ex) {
            throw new SQLException("数据库中存在非法工资数据", ex);
        }
        e.setEmpNo(rs.getString("emp_no"));
        e.setName(rs.getString("name"));
        e.setGender(rs.getString("gender"));
        e.setPhone(rs.getString("phone"));
        int deptId = rs.getInt("dept_id");
        e.setDeptId(rs.wasNull() ? null : deptId);
        e.setDeptName(rs.getString("dept_name"));
        Date hire = rs.getDate("hire_date");
        e.setHireDate(hire == null ? null : hire.toLocalDate());
        e.setStatus(rs.getString("status"));
        return e;
    }
}
