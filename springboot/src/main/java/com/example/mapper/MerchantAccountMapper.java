package com.example.mapper;

import com.example.entity.MerchantAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商家资金账户Mapper
 */
@Mapper
public interface MerchantAccountMapper {
    /**
     * 根据商家ID获取账户信息
     */
    MerchantAccount getByMerchantId(Integer merchantId);

    /**
     * 创建商家账户
     */
    int create(MerchantAccount account);

    /**
     * 更新商家账户
     */
    int update(MerchantAccount account);

    /**
     * 更新可用余额
     */
    int updateAvailableBalance(Integer merchantId, java.math.BigDecimal amount);

    /**
     * 更新待结算金额
     */
    int updatePendingSettlement(Integer merchantId, java.math.BigDecimal amount);
}
