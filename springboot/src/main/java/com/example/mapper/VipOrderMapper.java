package com.example.mapper;

import com.example.entity.VipOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VipOrderMapper {

        @Insert("INSERT INTO vip_order(order_no, seller_id, amount, pay_type, vip_type, status, create_time) " +
                        "VALUES(#{orderNo}, #{sellerId}, #{amount}, #{payType}, #{vipType}, #{status}, #{createTime})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(VipOrder vipOrder);

        @Select("SELECT * FROM vip_order WHERE id = #{id}")
        VipOrder selectById(Integer id);

        @Select("SELECT * FROM vip_order WHERE order_no = #{orderNo}")
        VipOrder selectByOrderNo(String orderNo);

        @Update("UPDATE vip_order SET status = #{status}, pay_time = #{payTime} WHERE id = #{id}")
        int updateStatus(@Param("id") Integer id, @Param("status") String status,
                        @Param("payTime") java.time.LocalDateTime payTime);

        @Select("SELECT * FROM vip_order WHERE seller_id = #{sellerId} ORDER BY create_time DESC")
        List<VipOrder> selectBySellerId(Integer sellerId);

        @Select("SELECT * FROM vip_order WHERE seller_id = #{sellerId} AND status = 'PAID' ORDER BY pay_time DESC LIMIT 1")
        VipOrder selectLatestPaidBySellerId(Integer sellerId);

        @Update("UPDATE vip_order SET status = 'CANCELLED' WHERE status = 'UNPAID' AND create_time < #{expireTime}")
        int cancelExpiredOrders(@Param("expireTime") java.time.LocalDateTime expireTime);

        @Select("SELECT * FROM vip_order WHERE seller_id = #{sellerId} AND status = 'UNPAID' ORDER BY create_time DESC")
        List<VipOrder> selectUnpaidBySellerId(Integer sellerId);
}
