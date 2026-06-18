package com.checkin.mapper;

import com.checkin.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * 登录用户 Mapper。
 *
 * <p>该接口只负责认证阶段所需的用户查询。业务模块中的课程、签到、教室等查询
 * 放在 AppMapper 中，避免登录逻辑和业务管理逻辑混在一起。</p>
 */
@Mapper // 告诉 MyBatis 这是一个 Mapper 接口，运行时会为它生成代理对象。
public interface UserMapper {
    /**
     * 根据用户名查询用户。
     *
     * <p>SQL 中使用别名把数据库的大写字段名映射到 Java 小驼峰属性名，
     * 例如 UserId -> userId，Username -> username。</p>
     *
     * @param username 登录用户名。
     * @return 找到用户时返回 Optional<User>，否则返回 Optional.empty()。
     */
    @Select("""
            SELECT UserId AS userId, Username AS username, Password AS password,
                   Role AS role, Name AS name, RefId AS refId,
                   CreatedAt AS createdAt, UpdatedAt AS updatedAt
            FROM user
            WHERE Username = #{username}
            LIMIT 1
            """)
    Optional<User> findByUsername(@Param("username") String username);
}