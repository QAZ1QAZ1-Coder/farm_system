package com.example.mapper;

import com.example.entity.Merchant;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MerchantMapper {
        @Select("select * from merchant where phone = #{phone}")
        Merchant findByPhone(String phone);

        @Select("select * from merchant where username = #{username}")
        List<Merchant> findByUsername(String username);

        @Select("select * from merchant where email = #{email}")
        Merchant findByEmail(String email);

        @Select("select * from merchant where shop_name = #{shopName}")
        Merchant findByShopName(String shopName);

        @Select("select * from merchant where id = #{id}")
        Merchant findById(Integer id);

        @Insert("insert into merchant(phone, password, shop_name, username, id_card, email, description, license, logo, status, create_time, update_time) values(#{phone}, #{password}, #{shopName}, #{username}, #{idCard}, #{email}, #{description}, #{license}, #{logo}, #{status}, #{createTime}, #{updateTime})")
        int insert(Merchant merchant);

        @Update("update merchant set password = #{password} where id = #{id}")
        int updatePassword(Merchant merchant);

        @Update("update merchant set shop_name = #{shopName}, username = #{username}, id_card = #{idCard}, email = #{email}, description = #{description}, logo = #{logo}, banner = #{banner}, update_time = #{updateTime} where id = #{id}")
        int updateInfo(Merchant merchant);

        // 管理员方法 - 排序规则：待审核 > 会员 > 普通
        @Select({ "<script>",
                        "select * from merchant",
                        "<where>",
                        "<if test='keyword != null and keyword != \"\"'>",
                        "(phone like concat('%', #{keyword}, '%') or shop_name like concat('%', #{keyword}, '%'))",
                        "</if>",
                        "<if test='status != null and status != \"\"'>",
                        "and status = #{status}",
                        "</if>",
                        "</where>",
                        "order by CASE WHEN status = 'PENDING' THEN 0 ELSE (CASE WHEN vip_status = 1 THEN 1 ELSE 2 END) END, id desc limit #{pageSize} offset #{offset}",
                        "</script>"
        })
        List<Merchant> findAll(int pageSize, int offset, String keyword, String status);

        @Select("select count(*) from merchant")
        int count();

        @Select("select count(*) from merchant where status = #{status}")
        int countByStatus(String status);

        @Update({ "<script>",
                        "update merchant set status = #{status}, update_time = now()",
                        "<if test='rejectReason != null'>, reject_reason = #{rejectReason}</if>",
                        "<if test='disableReason != null'>, disable_reason = #{disableReason}</if>",
                        "<if test='disableReason == null and status == \"NORMAL\"'>, disable_reason = null</if>",
                        " where id = #{id}",
                        "</script>"
        })
        int updateStatus(Integer id, String status, String rejectReason, String disableReason);

        @Select("select * from merchant where status = 'PENDING' order by create_time desc")
        List<Merchant> findPendingMerchants();

        @Select("select count(*) from merchant where status = 'PENDING'")
        int countPending();

        @Update("UPDATE merchant SET vip_status = #{vipStatus}, commission_rate = #{commissionRate}, vip_expire_time = #{vipExpireTime}, update_time = NOW() WHERE id = #{id}")
        int updateVip(@Param("id") Integer id, @Param("vipStatus") Integer vipStatus,
                        @Param("commissionRate") java.math.BigDecimal commissionRate,
                        @Param("vipExpireTime") java.util.Date vipExpireTime);

        @Select("SELECT COALESCE(SUM(platform_fee), 0) FROM orders WHERE status NOT IN ('待支付', '已取消') AND time >= #{start} AND time < #{end}")
        java.math.BigDecimal sumPlatformFeeBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COUNT(*) FROM vip_order WHERE status = 'PAID' AND pay_time >= #{start} AND pay_time < #{end}")
        int countVipPaidBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(amount), 0) FROM vip_order WHERE status = 'PAID' AND pay_time >= #{start} AND pay_time < #{end}")
        java.math.BigDecimal sumVipIncomeBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT * FROM merchant WHERE vip_status = 1 AND vip_expire_time IS NOT NULL AND vip_expire_time < NOW()")
        List<Merchant> findAllExpiredVip();
}