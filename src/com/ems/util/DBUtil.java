package com.ems.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 工具类：加载驱动并获取数据库连接。
 * 连接参数放在 classpath 的 db.properties 中，不硬编码在 Java 代码里。
 * 静态块加载驱动，只执行一次。
 */
public class DBUtil {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        // try-with-resources 保证配置文件流在异常时也能自动关闭
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下找不到 db.properties");
            }
            Properties p = new Properties();
            p.load(in);
            URL = p.getProperty("jdbc.url");
            USERNAME = p.getProperty("jdbc.username");
            PASSWORD = p.getProperty("jdbc.password");
            Class.forName(p.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
