package com.ems.exception;

/** 登录失败：用户名或密码错误 */
public class AuthException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public AuthException(String message) {
        super(message);
    }
}
