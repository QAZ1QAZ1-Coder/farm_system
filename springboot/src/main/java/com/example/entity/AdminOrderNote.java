package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminOrderNote {
    private Integer id;
    private Integer orderId;
    private Integer adminId;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private String adminName;
    private String adminUsername;
    private String orderNo;
}
