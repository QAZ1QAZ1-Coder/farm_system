package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperateLog {
    private Integer id;
    private Integer adminId;
    private String adminName;
    private Integer orderId;
    private String orderNo;
    private String actionType;
    private String description;
    private LocalDateTime createTime;
}
