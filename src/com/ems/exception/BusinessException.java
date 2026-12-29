package com.ems.exception;

/**
 * 业务异常基类。
 * 继承 Exception 属于受检异常：调用方必须显式处理，
 * 保证业务错误不会像 RuntimeException 那样被悄悄吞掉。
 * 传递链路：DAO 包装 SQLException -> Service 抛出 -> Servlet 捕获 -> error.jsp 展示。
 */
public class BusinessException extends Exception {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
