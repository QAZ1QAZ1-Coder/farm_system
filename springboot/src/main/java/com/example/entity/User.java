package com.example.entity;

import lombok.Data;

/**
 * 用户
 */
@Data
public class User extends Account {

    /** ID */
    private Integer id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 姓名 */
    private String name;
    /** 头像 */
    private String avatar;
    /** 角色标识 */
    private String role;
    private String sex;
    private String phone;
    private String email;
    /** 简介 */
    private String bio;
    /** 生日 */
    private String birthday;
    /** 账号 */
    private String account;
    /** 账号最后修改时间 */
    private String lastUsernameEditTime;
    /** 注册时间 */
    private String createdAt;
    /** 最近登录时间 */
    private String lastLoginTime;
    /** 是否禁用 */
    private Boolean isDisabled;
    /** 封禁原因 */
    private String banReason;
    /** 微信OpenID */
    private String openid;
    /** 登录方式 */
    private String loginType;
    /** 是否VIP会员 (0-否 1-是) */
    private Integer isVip;

}