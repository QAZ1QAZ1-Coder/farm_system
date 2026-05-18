package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AdminOrderListVO {
    private Integer id;
    private String orderNo;
    private String shopName;
    private String buyerNickname;
    private String goodsSummary;
    private BigDecimal totalAmount;
    private String status;
    private String createTime;
    private Integer merchantId;
    private Integer userId;
}
