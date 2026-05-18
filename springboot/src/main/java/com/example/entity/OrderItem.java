package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItem {
    private Integer id;
    private Integer orderId;
    private String orderNo;
    private Integer goodsId;
    private String goodsName;
    private String goodsImg;
    private BigDecimal price;
    private Integer num;
    private BigDecimal total;
    private LocalDateTime createTime;
}
