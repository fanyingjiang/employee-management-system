package com.ems.entity;

import com.ems.exception.InvalidSalaryException;

/**
 * 全职员工：月薪制。
 * setter 中做业务校验，非法工资抛出 InvalidSalaryException。
 */
public class FullTimeEmployee extends Employee implements SalaryCalculable {

    private static final long serialVersionUID = 1L;

    private double baseSalary; // 月薪

    public FullTimeEmployee() {
        super("fulltime");
    }

    @Override
    public double calcSalary() {
        return baseSalary;
    }

    @Override
    public String getSalaryText() {
        return String.format("%.2f 元/月", baseSalary);
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) throws InvalidSalaryException {
        if (baseSalary < 0 || baseSalary > 1000000) {
            throw new InvalidSalaryException("月薪必须在 0 ~ 1000000 之间，当前输入：" + baseSalary);
        }
        this.baseSalary = baseSalary;
    }
}
