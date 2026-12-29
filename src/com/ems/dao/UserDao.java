package com.ems.dao;

import com.ems.entity.User;
import com.ems.exception.BusinessException;
import com.ems.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录用户 DAO。findByNo 的"编号"即用户名。
 */
public class UserDao implements Dao<User> {

    @Override
    public int insert(User u) throws BusinessException {
        String sql = "INSERT INTO `user`(username,password,salt,role,emp_no) VALUES(?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getEmpNo());
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("注册失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int update(User u) throws BusinessException {
        String sql = "UPDATE `user` SET password=?,salt=?,role=?,emp_no=? WHERE username=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getPassword());
            ps.setString(2, u.getSalt());
            ps.setString(3, u.getRole());
            ps.setString(4, u.getEmpNo());
            ps.setString(5, u.getUsername());
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("更新用户失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public int deleteByNo(String username) throws BusinessException {
        String sql = "DELETE FROM `user` WHERE username=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BusinessException("删除用户失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public User findByNo(String username) throws BusinessException {
        String sql = "SELECT * FROM `user` WHERE username=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw new BusinessException("查询用户失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public List<User> findAll() throws BusinessException {
        String sql = "SELECT * FROM `user` ORDER BY id";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new BusinessException("查询用户列表失败：" + ex.getMessage(), ex);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setSalt(rs.getString("salt"));
        u.setRole(rs.getString("role"));
        u.setEmpNo(rs.getString("emp_no"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }
}
