package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VipOrder {
    private Integer id;
    private String orderNo;
    private Integer sellerId;
    private BigDecimal amount;
    private String payType;
    private String vipType;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
}
