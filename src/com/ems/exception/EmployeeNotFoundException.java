package com.ems.exception;

/** 按工号查不到员工 */
public class EmployeeNotFoundException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public EmployeeNotFoundException(String empNo) {
        super("工号为 " + empNo + " 的员工不存在");
    }
}
