package com.checkin.domain;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库 user 表。
 *
 * <p>该类只保存用户基础信息：登录名、加密密码、角色、真实姓名以及学生学号等关联 ID。
 * 登录成功后，界面会根据 role 决定进入学生端、教师端或管理员端。</p>
 */
public class User {
    /** 用户主键，对应 user.UserId。 */
    private Integer userId;
    /** 登录用户名，对应 user.Username。学生通常使用学号作为用户名。 */
    private String username;
    /** BCrypt 加密后的密码，对应 user.Password。 */
    private String password;
    /** 角色编码：0 学生、1 教师、2 管理员。 */
    private Integer role;
    /** 用户真实姓名，用于界面欢迎语和管理列表展示。 */
    private String name;
    /** 关联业务 ID。学生用户通常关联 student.Sno，教师/管理员可为空。 */
    private String refId;
    /** 创建时间，对应 user.CreatedAt。 */
    private LocalDateTime createdAt;
    /** 更新时间，对应 user.UpdatedAt。 */
    private LocalDateTime updatedAt;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /**
     * 将数字角色转换为 UserRole 枚举，便于界面根据角色分流。
     */
    public UserRole getUserRole() { return UserRole.fromCode(role); }
}