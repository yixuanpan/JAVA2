package com.checkin.domain;

/**
 * 用户角色枚举。
 *
 * <p>数据库 user.Role 字段使用数字保存角色：0 表示学生，1 表示教师，2 表示管理员。
 * 该枚举负责把数据库中的数字转换为代码中更容易理解的角色名称，并提供界面显示文字。</p>
 */
public enum UserRole {
    STUDENT(0, "学生"),
    TEACHER(1, "教师"),
    ADMIN(2, "管理员");

    /** 数据库中保存的角色编码。 */
    private final int code;
    /** 界面中展示给用户看的中文名称。 */
    private final String displayName;

    UserRole(int code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public int getCode() { return code; }
    public String getDisplayName() { return displayName; }

    /**
     * 将数据库角色编码转换为枚举。
     *
     * @param code 数据库 user.Role 字段值。
     * @return 对应角色枚举。
     * @throws IllegalArgumentException 当数据库中出现未定义角色值时抛出。
     */
    public static UserRole fromCode(int code) {
        for (UserRole role : values()) {
            if (role.code == code) return role;
        }
        throw new IllegalArgumentException("未知用户角色: " + code);
    }
}