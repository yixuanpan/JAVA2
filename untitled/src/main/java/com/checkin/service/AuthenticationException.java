package com.checkin.service;

/**
 * 登录认证异常。
 *
 * <p>当用户名为空、密码为空、用户不存在或密码错误时抛出该异常。
 * Swing 登录界面会捕获该异常，并把异常消息显示给用户。</p>
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}