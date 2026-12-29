package com.ems.service;

import com.ems.dao.DeptDao;
import com.ems.dao.EmployeeDao;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.entity.SalaryCalculable;
import com.ems.exception.BusinessException;
import com.ems.exception.DuplicateEmployeeException;
import com.ems.exception.EmployeeNotFoundException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工业务层：内存缓存、同步锁、增删改查与统计。
 *
 * 内存缓存双结构：
 *  - ArrayList<Employee>：列表页顺序展示、遍历统计。数组结构按下标随机访问 O(1)，
 *    表格展示友好；本场景没有频繁头部插删，所以不选 LinkedList。
 *  - HashMap<String,Employee>：按工号精确查、判重，哈希查找 O(1)。
 *
 * 一致性策略：数据库是唯一真实来源，增删改先写库，成功后在同一把锁内更新缓存。
 * 线程安全：Web 请求线程与后台转正线程都会写缓存，
 * 所有写操作对同一个 cacheLock 加 synchronized，保证同一时刻只有一条线程在改。
 */
public class EmployeeService {

    private final EmployeeDao employeeDao = new EmployeeDao();
    private final DeptDao deptDao = new DeptDao();

    private final List<Employee> employeeList = new ArrayList<>();
    private final Map<String, Employee> employeeMap = new HashMap<>();
    private final Object cacheLock = new Object(); // 唯一的缓存锁

    private final File backupFile;
    private volatile boolean backupMode = false; // true=数据库不可用，当前为备份只读数据

    public EmployeeService(File dataDir) {
        this.backupFile = new File(dataDir, "employees.dat");
    }

    /** 启动时从数据库加载全量数据进内存 */
    public void loadFromDb() throws BusinessException {
        List<Employee> all = employeeDao.findAll();
        synchronized (cacheLock) {
            employeeList.clear();
            employeeMap.clear();
            for (Employee e : all) {
                employeeList.add(e);
                employeeMap.put(e.getEmpNo(), e);
            }
        }
        backupMode = false;
        System.out.println("[启动] 从数据库加载员工 " + all.size() + " 人");
    }

    public boolean isBackupMode() {
        return backupMode;
    }

    /** 返回缓存副本，避免页面遍历过程中缓存被其他线程修改 */
    public List<Employee> listAll() {
        synchronized (cacheLock) {
            return new ArrayList<>(employeeList);
        }
    }

    public Employee getByNo(String empNo) throws EmployeeNotFoundException {
        synchronized (cacheLock) {
            Employee e = employeeMap.get(empNo);
            if (e == null) {
                throw new EmployeeNotFoundException(empNo);
            }
            return e;
        }
    }

    /** 按工号/姓名模糊搜索 */
    public List<Employee> search(String keyword) {
        synchronized (cacheLock) {
            List<Employee> result = new ArrayList<>();
            if (keyword == null || keyword.trim().isEmpty()) {
                result.addAll(employeeList);
                return result;
            }
            String kw = keyword.trim();
            for (Employee e : employeeList) {
                if (e.getEmpNo().contains(kw) || e.getName().contains(kw)) {
                    result.add(e);
                }
            }
            return result;
        }
    }

    public void add(Employee e) throws BusinessException {
        synchronized (cacheLock) {
            if (employeeMap.containsKey(e.getEmpNo())) {
                throw new DuplicateEmployeeException(e.getEmpNo());
            }
            employeeDao.insert(e);          // 先写库
            // 表单只带 dept_id，回读一次才能拿到联表查出的 dept_name，否则列表里部门会显示 “-”
            Employee saved = employeeDao.findByNo(e.getEmpNo());
            Employee target = saved == null ? e : saved;
            employeeList.add(target);       // 成功后更新缓存
            employeeMap.put(target.getEmpNo(), target);
        }
    }

    public void update(Employee e) throws BusinessException {
        synchronized (cacheLock) {
            Employee old = employeeMap.get(e.getEmpNo());
            if (old == null) {
                throw new EmployeeNotFoundException(e.getEmpNo());
            }
            employeeDao.update(e);
            // 表单只带 dept_id，回读一次才能拿到联表查出的 dept_name
            Employee saved = employeeDao.findByNo(e.getEmpNo());
            Employee target = saved == null ? e : saved;
            employeeList.set(employeeList.indexOf(old), target);
            employeeMap.put(target.getEmpNo(), target);
        }
    }

    public void delete(String empNo) throws BusinessException {
        synchronized (cacheLock) {
            Employee old = employeeMap.get(empNo);
            if (old == null) {
                throw new EmployeeNotFoundException(empNo);
            }
            employeeDao.deleteWithUnbind(empNo); // 事务：解绑用户 + 删员工
            employeeList.remove(old);
            employeeMap.remove(empNo);
        }
    }

    public List<Department> listDepts() throws BusinessException {
        return deptDao.findAll();
    }

    /**
     * 工资统计：通过接口引用调用 calcSalary()。
     * 同一段代码，SalaryCalculable 引用指向全职/兼职不同对象，
     * calcSalary() 运行时动态绑定到各自的实现。
     */
    public Map<String, Object> stats() {
        synchronized (cacheLock) {
            double total = 0;
            int fullTime = 0;
            int partTime = 0;
            int regular = 0;
            int probation = 0;
            Map<String, Integer> deptCount = new LinkedHashMap<>();
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Employee e : employeeList) {
                SalaryCalculable s = (SalaryCalculable) e; // 父类型引用指向子类对象
                double salary = s.calcSalary();            // 多态调用：各算各的
                total += salary;
                if ("parttime".equals(e.getEmpType())) {
                    partTime++;
                } else {
                    fullTime++;
                }
                if ("regular".equals(e.getStatus())) {
                    regular++;
                } else {
                    probation++;
                }
                String dept = e.getDeptName() == null ? "未分配" : e.getDeptName();
                deptCount.merge(dept, 1, Integer::sum);

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("empNo", e.getEmpNo());
                row.put("name", e.getName());
                row.put("typeName", e.getTypeName());
                row.put("salaryText", e.getSalaryText());
                row.put("salary", salary);
                rows.add(row);
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("totalSalary", total);
            result.put("avgSalary", employeeList.isEmpty() ? 0 : total / employeeList.size());
            result.put("fullTimeCount", fullTime);
            result.put("partTimeCount", partTime);
            result.put("regularCount", regular);
            result.put("probationCount", probation);
            result.put("headCount", employeeList.size());
            result.put("deptCount", deptCount);
            result.put("rows", rows);
            return result;
        }
    }

    /**
     * 试用期转正检查：由后台守护线程每 30 秒调用一次。
     * 入职满 90 天且仍为试用期的员工 -> 更新数据库 + 更新缓存。
     * 返回本轮转正人数。
     */
    public int checkProbation() throws BusinessException {
        synchronized (cacheLock) {
            LocalDate deadline = LocalDate.now().minusDays(90);
            int promoted = 0;
            for (Employee e : employeeList) {
                if ("probation".equals(e.getStatus())
                        && e.getHireDate() != null
                        && !e.getHireDate().isAfter(deadline)) {
                    employeeDao.updateStatus(e.getEmpNo(), "regular");
                    e.setStatus("regular");
                    promoted++;
                    System.out.println("[转正线程] 员工 " + e.getEmpNo() + " " + e.getName()
                            + " 入职已满90天，自动转正");
                }
            }
            return promoted;
        }
    }

    /** 容器关闭时：ObjectOutputStream 把缓存序列化到本地文件 */
    public void saveToFile() throws IOException {
        synchronized (cacheLock) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(backupFile))) {
                oos.writeObject(new ArrayList<>(employeeList));
            }
            System.out.println("[关闭] 已备份员工数据到 " + backupFile.getAbsolutePath());
        }
    }

    /** 数据库不可用时的兜底：ObjectInputStream 从备份恢复（只读模式） */
    @SuppressWarnings("unchecked")
    public void restoreFromFile() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(backupFile))) {
            List<Employee> restored = (List<Employee>) ois.readObject();
            synchronized (cacheLock) {
                employeeList.clear();
                employeeMap.clear();
                for (Employee e : restored) {
                    employeeList.add(e);
                    employeeMap.put(e.getEmpNo(), e);
                }
            }
            backupMode = true;
            System.out.println("[启动] 数据库不可用，已从备份恢复员工 " + restored.size() + " 人（只读模式）");
        }
    }
}
