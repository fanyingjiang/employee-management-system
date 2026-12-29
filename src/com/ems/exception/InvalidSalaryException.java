package com.ems.exception;

/** 工资/工时等数值非法 */
public class InvalidSalaryException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public InvalidSalaryException(String message) {
        super(message);
    }
}
