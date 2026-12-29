package com.ems.entity;

import java.time.LocalDate;

/**
 * 员工类：继承 Person，封装员工通用属性。
 * 声明为抽象类：员工必须明确是全职或兼职，不允许存在"无类型"员工。
 * 两个子类 FullTimeEmployee / PartTimeEmployee 实现 SalaryCalculable 接口，
 * 工资统计时通过接口引用做多态调用。
 */
public abstract class Employee extends Person {

    private static final long serialVersionUID = 1L;

    private String empNo;          // 工号（业务主键）
    private Integer deptId;        // 部门 id
    private String deptName;       // 部门名（联表查询带出，方便页面展示）
    private LocalDate hireDate;    // 入职日期
    private String status;         // probation 试用期 / regular 已转正
    private final String empType;  // fulltime / parttime，由子类构造器确定

    protected Employee(String empType) {
        this.empType = empType;
        this.status = "probation";
    }

    /** 页面展示用的工资说明文字，由子类各自实现 */
    public abstract String getSalaryText();

    @Override
    public String describe() {
        return empNo + " " + getName() + "（" + getTypeName() + "，" + getDeptName() + "）";
    }

    public String getEmpNo() {
        return empNo;
    }

    public void setEmpNo(String empNo) {
        this.empNo = empNo;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEmpType() {
        return empType;
    }

    /** 页面展示：类型中文名 */
    public String getTypeName() {
        return "parttime".equals(empType) ? "兼职" : "全职";
    }

    /** 页面展示：状态中文名 */
    public String getStatusName() {
        return "regular".equals(status) ? "已转正" : "试用期";
    }
}
