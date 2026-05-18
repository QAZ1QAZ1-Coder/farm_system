package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class WithdrawalRecord {
    private Integer id;
    private Integer merchantId;
    private BigDecimal amount;
    
    private String bankName;
    private String bankCardNumb;
    private String cardHolderName;
    
    private String withdrawType;
    private String wechatAccount;
    private String alipayAccount;
    private String realName;
    
    private String status;
    private String failReason;
    
    private Date applyTime;
    private Date processTime;
}
