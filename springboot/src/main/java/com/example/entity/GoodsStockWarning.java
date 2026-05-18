package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class GoodsStockWarning {
    private Integer id;
    private Integer goodsId;
    private Integer merchantId;
    private Integer warningSent;
    private Date createTime;
    private Date updateTime;
}
