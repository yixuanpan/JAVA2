package com.checkin.security;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

/**
 * 密码加密与校验组件。
 *
 * <p>数据库脚本中的 user.Password 字段保存的是 BCrypt 哈希值，而不是明文密码。
 * 该组件封装 jBCrypt 的加密和比对逻辑，避免业务层直接依赖第三方工具类。</p>
 */
@Component // 注册为 Spring Bean，供认证服务和用户管理功能注入使用。
public class PasswordEncoder {
    /** BCrypt 计算强度。数值越大越安全，但登录和创建用户时耗时也越长。 */
    private static final int LOG_ROUNDS = 12;

    /**
     * 将明文密码加密为 BCrypt 哈希。
     *
     * @param rawPassword 用户输入的明文密码。
     * @return 可保存到 user.Password 字段的 BCrypt 哈希字符串。
     */
    public String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(LOG_ROUNDS));
    }

    /**
     * 校验明文密码是否与数据库中的 BCrypt 哈希匹配。
     *
     * @param rawPassword 用户登录时输入的明文密码。
     * @param encryptedPassword 数据库中保存的 BCrypt 哈希。
     * @return 匹配返回 true，否则返回 false。
     */
    public boolean matches(String rawPassword, String encryptedPassword) {
        // 空值直接视为失败，避免 BCrypt 工具抛异常，也避免空密码误通过。
        if (rawPassword == null || encryptedPassword == null || encryptedPassword.isBlank()) {
            return false;
        }
        return BCrypt.checkpw(rawPassword, encryptedPassword);
    }
}