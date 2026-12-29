package com.ems.exception;

/** 注册时用户名已存在 */
public class UserExistsException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public UserExistsException(String username) {
        super("用户名 " + username + " 已被注册，请换一个");
    }
}
