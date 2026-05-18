package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class GoodsStock {
    private Integer id;
    private Integer merchantId;
    private Integer goodsId;
    private Integer num;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String supplierName;
    private String supplierPhone;
    private String channel;
    private String date;
    private String comment;
    private Boolean isRestock;
    private String status;
    private Date createTime;
    private Date updateTime;

    private String goodsName;
    private String goodsImage;
}
