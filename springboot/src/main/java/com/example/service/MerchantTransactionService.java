package com.example.service;

import com.example.entity.MerchantTransaction;
import com.example.mapper.MerchantTransactionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商家交易记录Service
 */
@Service
public class MerchantTransactionService {

    @Resource
    private MerchantTransactionMapper merchantTransactionMapper;

    /**
     * 根据商家ID获取交易记录列表
     */
    public List<MerchantTransaction> getByMerchantId(Integer merchantId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return merchantTransactionMapper.getByMerchantId(merchantId, offset, size);
    }

    /**
     * 获取商家交易记录总数
     */
    public int countByMerchantId(Integer merchantId) {
        return merchantTransactionMapper.countByMerchantId(merchantId);
    }

    /**
     * 创建交易记录
     */
    public boolean create(MerchantTransaction transaction) {
        return merchantTransactionMapper.create(transaction) > 0;
    }

    /**
     * 更新交易状态
     */
    public boolean updateStatus(Integer id, String status) {
        return merchantTransactionMapper.updateStatus(id, status) > 0;
    }

    /**
     * 更新交易状态和失败原因
     */
    public boolean updateStatusWithReason(Integer id, String status, String failReason) {
        return merchantTransactionMapper.updateStatusWithReason(id, status, failReason) > 0;
    }

    /**
     * 获取商家总收入
     */
    public BigDecimal getTotalIncomeByMerchantId(Integer merchantId) {
        BigDecimal result = merchantTransactionMapper.getTotalIncomeByMerchantId(merchantId);
        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * 获取商家总支出
     */
    public BigDecimal getTotalWithdrawByMerchantId(Integer merchantId) {
        BigDecimal result = merchantTransactionMapper.getTotalWithdrawByMerchantId(merchantId);
        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * 根据商家ID和类型查找交易记录
     */
    public List<MerchantTransaction> findByMerchantIdAndType(Integer merchantId, String type) {
        return merchantTransactionMapper.findByMerchantIdAndType(merchantId, type);
    }
}
