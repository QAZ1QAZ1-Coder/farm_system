package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class Merchant {
    private Integer id;
    private String phone;
    private String password;
    private String shopName;
    private String description;
    private String license;
    private String logo;
    private String banner;
    private String username;
    private String idCard;
    private String email;
    private String status;
    private String rejectReason;
    private String disableReason;
    private Date createTime;
    private Date updateTime;
    private String address;
    private Integer level;
    private BigDecimal rating;
    private Integer totalOrders;
    private BigDecimal totalSales;
    private Integer loginCount;
    private Date lastLoginTime;
    private Integer vipStatus;
    private BigDecimal commissionRate;
    private Date vipExpireTime;
}
