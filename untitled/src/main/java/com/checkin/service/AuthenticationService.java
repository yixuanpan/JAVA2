package com.checkin.service;

import com.checkin.domain.User;
import com.checkin.mapper.UserMapper;
import com.checkin.security.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 登录认证服务。
 *
 * <p>该服务连接“界面层”和“数据访问层”：LoginFrame 收集用户名和密码，
 * AuthenticationService 查询数据库并校验 BCrypt 密码，成功后返回 User 对象，失败则抛出可展示给用户的异常。</p>
 */
@Service // 注册为 Spring Service，便于 LoginFrame 构造函数注入。
public class AuthenticationService {
    /** 负责从 user 表查询用户。 */
    private final UserMapper userMapper;
    /** 负责 BCrypt 密码校验。 */
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 执行登录。
     *
     * @param username 界面输入的用户名。
     * @param password 界面输入的密码字符数组，使用 char[] 便于登录后清空内存。
     * @return 认证成功的用户信息。
     * @throws AuthenticationException 用户名/密码为空或认证失败时抛出。
     */
    public User login(String username, char[] password) {
        // 先做前端输入校验，避免无意义访问数据库。
        if (!StringUtils.hasText(username) || password == null || password.length == 0) {
            throw new AuthenticationException("请输入用户名和密码");
        }

        // jBCrypt 需要 String 类型参与校验，因此临时转换；LoginFrame 会在 finally 中清空 char[]。
        String rawPassword = new String(password);

        // 先按用户名查用户，再用 BCrypt 校验密码；任一环节失败都返回统一错误，避免泄露用户是否存在。
        return userMapper.findByUsername(username.trim())
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                .orElseThrow(() -> new AuthenticationException("用户名或密码错误"));
    }
}