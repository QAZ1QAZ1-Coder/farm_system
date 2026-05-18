package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class WithdrawalRequest {
    private Integer id;
    private Integer merchantId;
    private String merchantName;
    private BigDecimal amount;
    private String bankName;
    private String bankAccount;
    private String accountName;
    private String status;
    private String rejectReason;
    private Date applyTime;
    private Date processTime;
    private Integer processedBy;
    private String processorName;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
