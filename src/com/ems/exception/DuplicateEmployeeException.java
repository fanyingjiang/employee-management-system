package com.ems.exception;

/** 新增员工时工号重复 */
public class DuplicateEmployeeException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public DuplicateEmployeeException(String empNo) {
        super("工号 " + empNo + " 已存在，不能重复添加");
    }
}
