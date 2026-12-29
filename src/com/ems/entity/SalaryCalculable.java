package com.ems.entity;

/**
 * 可计算工资接口。
 * 由 FullTimeEmployee、PartTimeEmployee 两个子类分别实现，
 * 统计模块用 SalaryCalculable 引用统一调用 calcSalary()，
 * 运行时根据实际对象类型执行各自的计算逻辑。
 */
public interface SalaryCalculable {

    /** 计算当月应发工资 */
    double calcSalary();
}
