package com.ems.thread;

import com.ems.exception.BusinessException;
import com.ems.service.EmployeeService;

/**
 * 试用期转正后台线程。
 *
 * 实现说明：
 * 1. 继承 Thread 重写 run()，通过 start() 启动新线程。
 * 2. setDaemon(true) 设为守护线程：Web 容器退出时它自动结束。
 * 3. sleep 避免循环空转占满 CPU。
 * 4. 与 Web 请求线程共享员工缓存，写操作在 Service 内对同一把锁加 synchronized。
 */
public class ProbationCheckThread extends Thread {

    private final EmployeeService employeeService;
    private final long intervalMillis;

    public ProbationCheckThread(EmployeeService employeeService, long intervalMillis) {
        super("probation-check-thread");
        this.employeeService = employeeService;
        this.intervalMillis = intervalMillis;
        setDaemon(true); // 守护线程
    }

    @Override
    public void run() {
        System.out.println("[转正线程] 已启动，每 " + intervalMillis / 1000 + " 秒检查一次试用期");
        while (!isInterrupted()) {
            try {
                int n = employeeService.checkProbation();
                if (n > 0) {
                    System.out.println("[转正线程] 本轮自动转正 " + n + " 人");
                }
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                // 容器关闭时被 interrupt，恢复中断标记并退出循环
                interrupt();
                break;
            } catch (BusinessException e) {
                // 数据库异常（如备份只读模式）不终止线程，记录后下一轮重试
                System.err.println("[转正线程] 检查失败：" + e.getMessage());
                try {
                    Thread.sleep(intervalMillis);
                } catch (InterruptedException ie) {
                    interrupt();
                    break;
                }
            }
        }
        System.out.println("[转正线程] 已退出");
    }
}
