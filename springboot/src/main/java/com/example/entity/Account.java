package com.example.entity;

import lombok.Data;

/**
 * 角色用户父类
 */
@Data
public class Account {
    private Integer id;
    /** 用户名 */
    private String username;
    /** 名称 */
    private String name;
    /** 密码 */
    private String password;
    /** 角色标识 */
    private String role;
    /** 新密码 */
    private String newPassword;
    /** 头像 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    private String token; // 新增token字段
    /** 验证码 */
    private String verifyCode;
    /** 登录方式：password-密码登录，phone-验证码登录 */
    private String loginType;



}
