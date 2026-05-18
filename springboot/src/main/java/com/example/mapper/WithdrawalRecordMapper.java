package com.example.mapper;

import com.example.entity.WithdrawalRecord;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface WithdrawalRecordMapper {

    @Insert("INSERT INTO merchant_withdraw (merchant_id, amount, bank_name, bank_card_numb, card_holder_name, " +
            "withdraw_type, wechat_account, alipay_account, real_name, status, apply_time) " +
            "VALUES (#{merchantId}, #{amount}, #{bankName}, #{bankCardNumb}, #{cardHolderName}, " +
            "#{withdrawType}, #{wechatAccount}, #{alipayAccount}, #{realName}, 'processing', NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WithdrawalRecord record);

    @Update("UPDATE merchant_withdraw SET status = #{status}, process_time = NOW(), fail_reason = #{failReason} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status, @Param("failReason") String failReason);

    @Select("SELECT * FROM merchant_withdraw WHERE id = #{id}")
    WithdrawalRecord findById(@Param("id") Integer id);

    @Select("SELECT * FROM merchant_withdraw WHERE merchant_id = #{merchantId} ORDER BY apply_time DESC")
    List<WithdrawalRecord> findByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("<script>" +
            "SELECT * FROM merchant_withdraw" +
            "<where>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='merchantId != null'> AND merchant_id = #{merchantId}</if>" +
            "</where>" +
            " ORDER BY apply_time DESC LIMIT #{pageSize} OFFSET #{offset}" +
            "</script>")
    List<WithdrawalRecord> findAll(@Param("status") String status, @Param("merchantId") Integer merchantId,
                                     @Param("pageSize") int pageSize, @Param("offset") int offset);

    @Select("<script>" +
            "SELECT COUNT(*) FROM merchant_withdraw" +
            "<where>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='merchantId != null'> AND merchant_id = #{merchantId}</if>" +
            "</where>" +
            "</script>")
    int count(@Param("status") String status, @Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_withdraw WHERE merchant_id = #{merchantId} AND status IN ('success', 'processing')")
    BigDecimal sumTotalWithdrawByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_withdraw WHERE status IN ('success', 'processing')")
    BigDecimal sumAllProcessingAmount();
}
