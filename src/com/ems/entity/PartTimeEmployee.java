package com.ems.entity;

import com.ems.exception.InvalidSalaryException;

/**
 * 兼职员工：时薪制，工资 = 时薪 × 当月工时。
 */
public class PartTimeEmployee extends Employee implements SalaryCalculable {

    private static final long serialVersionUID = 1L;

    private double hourlyRate; // 时薪
    private int workHours;     // 当月工时

    public PartTimeEmployee() {
        super("parttime");
    }

    @Override
    public double calcSalary() {
        return hourlyRate * workHours;
    }

    @Override
    public String getSalaryText() {
        return String.format("%.2f 元/时 × %d 时", hourlyRate, workHours);
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) throws InvalidSalaryException {
        if (hourlyRate < 0 || hourlyRate > 10000) {
            throw new InvalidSalaryException("时薪必须在 0 ~ 10000 之间，当前输入：" + hourlyRate);
        }
        this.hourlyRate = hourlyRate;
    }

    public int getWorkHours() {
        return workHours;
    }

    public void setWorkHours(int workHours) throws InvalidSalaryException {
        if (workHours < 0 || workHours > 744) {
            throw new InvalidSalaryException("当月工时必须在 0 ~ 744 之间，当前输入：" + workHours);
        }
        this.workHours = workHours;
    }
}
