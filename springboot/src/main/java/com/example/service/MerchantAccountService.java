package com.example.service;

import com.example.entity.MerchantAccount;
import com.example.mapper.MerchantAccountMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 商家资金账户Service
 */
@Service
public class MerchantAccountService {

    @Resource
    private MerchantAccountMapper merchantAccountMapper;

    /**
     * 根据商家ID获取账户信息
     */
    public MerchantAccount getByMerchantId(Integer merchantId) {
        MerchantAccount account = merchantAccountMapper.getByMerchantId(merchantId);
        if (account == null) {
            // 如果账户不存在，创建一个新账户
            account = new MerchantAccount();
            account.setMerchantId(merchantId);
            account.setAvailableBalance(BigDecimal.ZERO);
            account.setPendingSettlement(BigDecimal.ZERO);
            account.setMonthlyIncome(BigDecimal.ZERO);
            account.setLastMonthIncome(BigDecimal.ZERO);
            account.setIncomeGrowth(0);
            merchantAccountMapper.create(account);
        }
        return account;
    }

    /**
     * 扣减可用余额
     */
    @Transactional
    public boolean deductAvailableBalance(Integer merchantId, BigDecimal amount) {
        MerchantAccount account = getByMerchantId(merchantId);
        if (account.getAvailableBalance().compareTo(amount) < 0) {
            return false; // 余额不足
        }
        return merchantAccountMapper.updateAvailableBalance(merchantId, amount.negate()) > 0;
    }

    /**
     * 增加可用余额
     */
    @Transactional
    public boolean addAvailableBalance(Integer merchantId, BigDecimal amount) {
        return merchantAccountMapper.updateAvailableBalance(merchantId, amount) > 0;
    }

    /**
     * 增加待结算金额
     */
    @Transactional
    public boolean addPendingSettlement(Integer merchantId, BigDecimal amount) {
        return merchantAccountMapper.updatePendingSettlement(merchantId, amount) > 0;
    }

    /**
     * 结算待结算金额到可用余额
     */
    @Transactional
    public boolean settlePendingToAvailable(Integer merchantId) {
        MerchantAccount account = getByMerchantId(merchantId);
        BigDecimal pendingAmount = account.getPendingSettlement();
        if (pendingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return true; // 没有待结算金额
        }
        // 先增加可用余额
        int addResult = merchantAccountMapper.updateAvailableBalance(merchantId, pendingAmount);
        if (addResult <= 0) {
            return false;
        }
        // 再减少待结算金额
        return merchantAccountMapper.updatePendingSettlement(merchantId, pendingAmount.negate()) > 0;
    }
}
