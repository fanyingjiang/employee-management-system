package com.ems.dao;

import com.ems.entity.Department;
import com.ems.exception.BusinessException;
import com.ems.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门 DAO。findByNo 的"编号"即部门名。
 */
public class DeptDao implements Dao<Department> {

    @Override
    public int insert(Department d) throws BusinessException {
        String sql = "INSERT INTO dept(name) VALUES(?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("新增部门失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int update(Department d) throws BusinessException {
        String sql = "UPDATE dept SET name=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setInt(2, d.getId());
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("修改部门失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int deleteByNo(String name) throws BusinessException {
        String sql = "DELETE FROM dept WHERE name=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("删除部门失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public Department findByNo(String name) throws BusinessException {
        String sql = "SELECT * FROM dept WHERE name=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Department(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException ex) {
            throw new BusinessException("查询部门失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Department> findAll() throws BusinessException {
        String sql = "SELECT * FROM dept ORDER BY id";
        List<Department> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(rs.getInt("id"), rs.getString("name")));
            }
            return list;
        } catch (SQLException ex) {
            throw new BusinessException("查询部门列表失败：" + ex.getMessage(), ex);
        }
    }
}
