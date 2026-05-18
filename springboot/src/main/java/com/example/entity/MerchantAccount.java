package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商家资金账户
 */
@Data
public class MerchantAccount {
    private Integer id;
    /** 商家ID */
    private Integer merchantId;
    /** 可用余额 */
    private BigDecimal availableBalance;
    /** 待结算金额 */
    private BigDecimal pendingSettlement;
    /** 本月收入 */
    private BigDecimal monthlyIncome;
    /** 上月收入 */
    private BigDecimal lastMonthIncome;
    /** 收入增长率 */
    private Integer incomeGrowth;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
