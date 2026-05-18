package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Goods {
    private Integer id;
    private Integer merchantId;
    private String shopName;
    private String shopLogo;
    private String name;
    private Integer sold;
    private String img;
    private String img1;
    private String img2;
    private String descr;
    private String specials;
    private BigDecimal price;
    private String unit;
    private Integer store;
    private BigDecimal shipFee; // 运费
    private Integer categoryId;
    private String categoryName;
    private String status;
    private java.util.Date createTime;
    private java.util.Date updateTime;
    private Integer shopVipStatus;
    private String merchantStatus;
    private Boolean excludeDisabledMerchant;
    private String sortBy;
}
