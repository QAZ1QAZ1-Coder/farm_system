package com.example.mapper;

import com.example.entity.MerchantTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商家交易记录Mapper
 */
@Mapper
public interface MerchantTransactionMapper {
    /**
     * 根据商家ID获取交易记录列表
     */
    List<MerchantTransaction> getByMerchantId(Integer merchantId, Integer page, Integer size);

    /**
     * 获取商家交易记录总数
     */
    int countByMerchantId(Integer merchantId);

    /**
     * 创建交易记录
     */
    int create(MerchantTransaction transaction);

    /**
     * 更新交易状态
     */
    int updateStatus(Integer id, String status);

    /**
     * 更新交易状态和失败原因
     */
    int updateStatusWithReason(@Param("id") Integer id, @Param("status") String status, @Param("failReason") String failReason);

    /**
     * 获取商家总收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_transaction WHERE merchant_id = #{merchantId} AND type = 'income' AND status = 'success'")
    BigDecimal getTotalIncomeByMerchantId(@Param("merchantId") Integer merchantId);

    /**
     * 获取商家总支出（提现和冻结）
     * 统计frozen、success、approved状态的提现金额（这些都会减少可用余额）
     */
    @Select("SELECT COALESCE(SUM(ABS(amount)), 0) FROM merchant_transaction WHERE merchant_id = #{merchantId} AND type = 'withdraw' AND status IN ('frozen', 'success', 'approved')")
    BigDecimal getTotalWithdrawByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_transaction WHERE merchant_id = #{merchantId} AND type = 'income' AND status = 'success'")
    BigDecimal sumIncomeByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("SELECT * FROM merchant_transaction WHERE merchant_id = #{merchantId} AND type = #{type} ORDER BY create_time DESC")
    List<MerchantTransaction> findByMerchantIdAndType(@Param("merchantId") Integer merchantId,
            @Param("type") String type);

    int insert(MerchantTransaction transaction);

    int updateById(MerchantTransaction transaction);
}
