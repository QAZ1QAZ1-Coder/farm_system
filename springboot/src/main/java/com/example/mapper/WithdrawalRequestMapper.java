package com.example.mapper;

import com.example.entity.WithdrawalRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WithdrawalRequestMapper {

    @Insert("INSERT INTO withdrawal_request (merchant_id, amount, bank_name, bank_account, account_name, status, apply_time, create_time) " +
            "VALUES (#{merchantId}, #{amount}, #{bankName}, #{bankAccount}, #{accountName}, 'pending', NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WithdrawalRequest request);

    @Update("UPDATE withdrawal_request SET status = #{status}, process_time = NOW(), processed_by = #{processedBy}, " +
            "reject_reason = #{rejectReason}, remark = #{remark}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status, 
                     @Param("processedBy") Integer processedBy, 
                     @Param("rejectReason") String rejectReason,
                     @Param("remark") String remark);

    @Select("SELECT wr.*, m.shop_name as merchant_name FROM withdrawal_request wr " +
            "LEFT JOIN merchant m ON wr.merchant_id = m.id WHERE wr.id = #{id}")
    WithdrawalRequest findById(@Param("id") Integer id);

    @Select("SELECT wr.*, m.shop_name as merchant_name FROM withdrawal_request wr " +
            "LEFT JOIN merchant m ON wr.merchant_id = m.id " +
            "WHERE wr.merchant_id = #{merchantId} ORDER BY wr.apply_time DESC")
    List<WithdrawalRequest> findByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("<script>" +
            "SELECT wr.*, m.shop_name as merchant_name FROM withdrawal_request wr " +
            "LEFT JOIN merchant m ON wr.merchant_id = m.id " +
            "<where>" +
            "<if test='status != null and status != \"\"'> AND wr.status = #{status}</if>" +
            "<if test='merchantId != null'> AND wr.merchant_id = #{merchantId}</if>" +
            "</where>" +
            "ORDER BY wr.apply_time DESC LIMIT #{pageSize} OFFSET #{offset}" +
            "</script>")
    List<WithdrawalRequest> findAll(@Param("status") String status, @Param("merchantId") Integer merchantId,
                                     @Param("pageSize") int pageSize, @Param("offset") int offset);

    @Select("<script>" +
            "SELECT COUNT(*) FROM withdrawal_request wr " +
            "<where>" +
            "<if test='status != null and status != \"\"'> AND wr.status = #{status}</if>" +
            "<if test='merchantId != null'> AND wr.merchant_id = #{merchantId}</if>" +
            "</where>" +
            "</script>")
    int count(@Param("status") String status, @Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM withdrawal_request WHERE merchant_id = #{merchantId} AND status = 'success'")
    java.math.BigDecimal sumSuccessAmountByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM withdrawal_request WHERE merchant_id = #{merchantId} AND status = 'pending'")
    java.math.BigDecimal sumPendingAmountByMerchantId(@Param("merchantId") Integer merchantId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM withdrawal_request WHERE status = 'pending'")
    java.math.BigDecimal sumAllPendingAmount();

    @Select("SELECT COALESCE(SUM(amount), 0) FROM withdrawal_request WHERE status = 'success' AND process_time >= #{start} AND process_time < #{end}")
    java.math.BigDecimal sumSuccessAmountBetween(@Param("start") String start, @Param("end") String end);
}
