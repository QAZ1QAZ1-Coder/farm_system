package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商家提现申请
 */
@Data
public class MerchantWithdraw {
    private Integer id;
    /** 商家ID */
    private Integer merchantId;
    /** 提现金额 */
    private BigDecimal amount;
    /** 提现方式：bank-银行卡，wechat-微信，alipay-支付宝 */
    private String withdrawType;
    /** 银行名称（银行卡提现） */
    private String bankName;
    /** 银行卡号（银行卡提现） */
    private String bankCardNumber;
    /** 持卡人姓名（银行卡提现） */
    private String cardHolderName;
    /** 微信号/微信账号（微信提现） */
    private String wechatAccount;
    /** 支付宝账号（支付宝提现） */
    private String alipayAccount;
    /** 收款人真实姓名 */
    private String realName;
    /** 提现状态：pending-处理中，success-已完成，failed-失败 */
    private String status;
    /** 失败原因 */
    private String failReason;
    /** 申请时间 */
    private Date applyTime;
    /** 处理时间 */
    private Date processTime;
}
