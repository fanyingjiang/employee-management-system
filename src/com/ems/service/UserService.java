package com.ems.service;

import com.ems.dao.UserDao;
import com.ems.entity.User;
import com.ems.exception.AuthException;
import com.ems.exception.BusinessException;
import com.ems.exception.UserExistsException;
import com.ems.util.PasswordUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户业务：注册 / 登录。
 * 用户名判重用 HashSet 缓存（去重语义天然匹配，查找 O(1)）；
 * 注册写入用 synchronized 防止两个请求同时注册同一用户名；
 * 登录结果用字符流追加写日志。
 */
public class UserService {

    private final UserDao userDao = new UserDao();
    private final Set<String> usernameCache = new HashSet<>();
    private final Object lock = new Object();
    private final File logFile;

    public UserService(File dataDir) {
        this.logFile = new File(dataDir, "login.log");
    }

    /** 启动时把已有用户名加载进判重缓存 */
    public void loadCache() throws BusinessException {
        synchronized (lock) {
            usernameCache.clear();
            for (User u : userDao.findAll()) {
                usernameCache.add(u.getUsername());
            }
        }
    }

    public void register(String username, String password, String empNo) throws BusinessException {
        if (username == null || username.trim().length() < 3 || username.trim().length() > 30) {
            throw new BusinessException("用户名长度必须在 3 ~ 30 之间");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessException("密码长度至少 6 位");
        }
        username = username.trim();
        synchronized (lock) {
            // 双重判重：内存缓存 + 数据库唯一约束兜底
            if (usernameCache.contains(username) || userDao.findByNo(username) != null) {
                throw new UserExistsException(username);
            }
            String salt = PasswordUtil.generateSalt();
            User u = new User();
            u.setUsername(username);
            u.setSalt(salt);
            u.setPassword(PasswordUtil.sha256Hex(password, salt));
            u.setRole("employee");
            u.setEmpNo(empNo == null || empNo.trim().isEmpty() ? null : empNo.trim());
            userDao.insert(u);
            usernameCache.add(username);
        }
    }

    public User login(String username, String password) throws BusinessException {
        User u = userDao.findByNo(username);
        boolean ok = u != null && PasswordUtil.matches(password, u.getSalt(), u.getPassword());
        writeLog(username, ok);
        if (!ok) {
            // 不区分"用户不存在"和"密码错误"，避免暴露用户名是否存在
            throw new AuthException("用户名或密码错误");
        }
        return u;
    }

    /** 登录日志：BufferedWriter + FileWriter(append=true)，try-with-resources 自动关流 */
    private void writeLog(String username, boolean success) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(logFile, true))) {
            w.write(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + " 用户 " + username + (success ? " 登录成功" : " 登录失败"));
            w.newLine();
        } catch (IOException e) {
            // 日志失败不影响登录主流程，只打印
            e.printStackTrace();
        }
    }
}
