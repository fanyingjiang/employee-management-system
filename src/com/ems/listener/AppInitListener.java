package com.ems.listener;

import com.ems.service.EmployeeService;
import com.ems.service.UserService;
import com.ems.thread.ProbationCheckThread;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.File;

/**
 * 应用生命周期监听器：启动时装配组件，关闭时持久化缓存。
 * contextInitialized：建数据目录 -> 加载数据库进缓存 -> 启动后台转正线程；
 *                     数据库不可用时从本地备份恢复（只读兜底）。
 * contextDestroyed： interrupt 后台线程 -> ObjectOutputStream 序列化缓存到本地文件。
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        File dataDir = new File(ctx.getRealPath("/"), "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        EmployeeService employeeService = new EmployeeService(dataDir);
        UserService userService = new UserService(dataDir);
        try {
            employeeService.loadFromDb();
            userService.loadCache();
        } catch (Exception e) {
            System.err.println("[启动] 数据库不可用：" + e.getMessage() + "，尝试从本地备份恢复...");
            try {
                employeeService.restoreFromFile();
            } catch (Exception ex) {
                System.err.println("[启动] 备份恢复也失败：" + ex.getMessage()
                        + "。请检查 MySQL 是否启动、db.properties 配置是否正确。");
            }
        }

        ctx.setAttribute("employeeService", employeeService);
        ctx.setAttribute("userService", userService);

        ProbationCheckThread thread = new ProbationCheckThread(employeeService, 30000);
        thread.start(); // 注意：start() 才新开线程
        ctx.setAttribute("checkThread", thread);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        Thread thread = (Thread) ctx.getAttribute("checkThread");
        if (thread != null) {
            thread.interrupt();
        }
        EmployeeService employeeService = (EmployeeService) ctx.getAttribute("employeeService");
        if (employeeService != null) {
            try {
                employeeService.saveToFile();
            } catch (Exception e) {
                System.err.println("[关闭] 备份失败：" + e.getMessage());
            }
        }
    }
}
