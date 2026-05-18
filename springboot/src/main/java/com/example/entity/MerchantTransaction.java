package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商家交易记录
 */
@Data
public class MerchantTransaction {
    private Integer id;
    /** 商家ID */
    private Integer merchantId;
    /** 交易类型：income-收入，withdraw-提现 */
    private String type;
    /** 交易金额 */
    private BigDecimal amount;
    /** 交易状态：pending-处理中，success-已完成，failed-失败 */
    private String status;
    /** 交易标题 */
    private String title;
    /** 交易详情 */
    private String subtitle;
    /** 商品图片（订单收入时） */
    private String goodsImg;
    /** 关联订单ID */
    private Integer orderId;
    /** 提现方式：bank-银行卡，wechat-微信，alipay-支付宝（仅提现类型时使用） */
    private String withdrawType;
    /** 失败/拒绝原因 */
    private String failReason;
    /** 备注 */
    private String remark;
    /** 交易时间 */
    private Date transactionTime;
    /** 创建时间 */
    private Date createTime;
}
