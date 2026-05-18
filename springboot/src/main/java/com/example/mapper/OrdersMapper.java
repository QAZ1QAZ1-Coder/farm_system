package com.example.mapper;

import com.example.entity.Orders;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 操作orders相关数据接口
 */
public interface OrdersMapper {

        /**
         * 新增
         */
        int insert(Orders orders);

        /**
         * 删除
         */
        @Delete("delete from orders where id = #{id}")
        int deleteById(Integer id);

        /**
         * 修改
         */
        int updateById(Orders orders);

        /**
         * 根据id查询
         */
        // @Select("select * from orders where id = #{id}")
        Orders selectById(Integer id);

        /**
         * 查询所有
         */
        List<Orders> selectAll(Orders orders);

        /**
         * 查询超时未支付的订单
         */
        List<Orders> selectExpiredOrders();

        /**
         * 根据订单号查询订单
         */
        List<Orders> selectByOrderNo(String orderNo);

        @Select("SELECT * FROM orders WHERE refund_status = '待审核'")
        List<Orders> selectRefundOrders();

        @Select("SELECT orders.*, COALESCE(oi.goods_name, goods.name) as goodsName, COALESCE(oi.goods_img, goods.img) as goodsImg, user.name as userName, "
                        +
                        "COALESCE(oi.price, goods.price) as price, COALESCE(oi.total, goods.price * orders.num) as total, COALESCE(oi.total, goods.price * orders.num, orders.total_amount, 0) as totalAmount, goods.specials as specials, goods.unit as unit "
                        +
                        "FROM orders " +
                        "LEFT JOIN goods ON orders.goods_id = goods.id " +
                        "LEFT JOIN order_item oi ON orders.id = oi.order_id " +
                        "LEFT JOIN user ON orders.user_id = user.id " +
                        "WHERE orders.user_id = #{userId} AND orders.refund_status IN ('待审核', '已同意', '退款中', '退货中') AND orders.user_deleted = 0 "
                        +
                        "ORDER BY orders.id DESC")
        List<Orders> selectRefundOrdersByUserId(@Param("userId") Integer userId);

        @Select("SELECT " +
                        "SUM(CASE WHEN status = '待支付' THEN 1 ELSE 0 END) as unpaid, " +
                        "SUM(CASE WHEN status = '待发货' THEN 1 ELSE 0 END) as unshipped, " +
                        "SUM(CASE WHEN status = '已发货' THEN 1 ELSE 0 END) as unreceived, " +
                        "SUM(CASE WHEN status = '已完成' AND NOT EXISTS (SELECT 1 FROM comment c WHERE c.order_id = orders.id AND c.goods_id = orders.goods_id AND c.status = 'normal') AND orders.time > DATE_SUB(NOW(), INTERVAL 7 DAY) THEN 1 ELSE 0 END) as unevaluated, "
                        +
                        "SUM(CASE WHEN refund_status IN ('待审核', '已同意', '退款中', '退货中') THEN 1 ELSE 0 END) as refund " +
                        "FROM orders WHERE user_id = #{userId} AND user_deleted = 0")
        java.util.Map<String, Integer> countByStatus(@Param("userId") Integer userId);

        @Select("SELECT " +
                        "SUM(CASE WHEN status = '待支付' THEN 1 ELSE 0 END) as unpaid, " +
                        "SUM(CASE WHEN status = '待发货' THEN 1 ELSE 0 END) as unshipped, " +
                        "SUM(CASE WHEN status = '已发货' THEN 1 ELSE 0 END) as unreceived, " +
                        "SUM(CASE WHEN status = '已完成' THEN 1 ELSE 0 END) as unevaluated, " +
                        "SUM(CASE WHEN refund_status IN ('待审核', '已同意') THEN 1 ELSE 0 END) as refund " +
                        "FROM orders WHERE merchant_id = #{merchantId}")
        java.util.Map<String, Object> countByMerchantId(@Param("merchantId") Integer merchantId);

        BigDecimal sumSalesBetween(@Param("merchantId") Integer merchantId, @Param("start") String start,
                        @Param("end") String end);

        BigDecimal sumSalesBetweenAll(@Param("start") String start, @Param("end") String end);

        Integer countPaidOrdersBetween(@Param("start") String start, @Param("end") String end);

        Integer countActiveUsersBetween(@Param("start") String start, @Param("end") String end);

        List<Map<String, Object>> sumSalesGroupByMonth(@Param("start") String start, @Param("end") String end);

        List<Orders> selectRecentDashboardOrders();

        List<Orders> selectRecentOrdersByMerchantId(@Param("merchantId") Integer merchantId);

        @Select("SELECT COUNT(DISTINCT orders.id) FROM orders WHERE orders.status = '已完成' AND orders.time >= #{start} AND orders.time < #{end}")
        Integer countCompletedOrdersBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COUNT(DISTINCT orders.id) FROM orders WHERE orders.status = '已退款' AND orders.time >= #{start} AND orders.time < #{end}")
        Integer countRefundOrdersBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN ('待发货', '已发货') AND time >= #{start} AND time < #{end}")
        BigDecimal sumPendingSettlementBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN ('待发货', '已发货') AND merchant_id = #{merchantId} AND time >= #{start} AND time < #{end}")
        BigDecimal sumPendingSettlementByMerchantBetween(@Param("merchantId") Integer merchantId,
                        @Param("start") String start,
                        @Param("end") String end);

        @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status = '已完成' AND time >= #{start} AND time < #{end}")
        BigDecimal sumSettledBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN ('已取消', '已退款') AND time >= #{start} AND time < #{end}")
        BigDecimal sumCancelledRefundedBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status NOT IN ('待支付', '已取消') AND time >= #{start} AND time < #{end}")
        BigDecimal sumPaidOrdersBetween(@Param("start") String start, @Param("end") String end);

        @Select("SELECT COALESCE(SUM(COALESCE(seller_income, total_amount * (1 - 0.08))), 0) FROM orders WHERE status = '已完成' AND merchant_id = #{merchantId} AND time >= #{start} AND time < #{end}")
        BigDecimal sumSellerIncomeBetween(@Param("merchantId") Integer merchantId, @Param("start") String start,
                        @Param("end") String end);

        @Select("SELECT COUNT(*) FROM orders WHERE merchant_id = #{merchantId} AND time >= #{start} AND time < #{end}")
        Integer countMerchantOrdersBetween(@Param("merchantId") Integer merchantId, @Param("start") String start,
                        @Param("end") String end);

        @Select("SELECT g.name as name, COALESCE(SUM(o.num), 0) as salesCount, COALESCE(SUM(o.total_amount), 0) as salesAmount "
                        +
                        "FROM orders o JOIN goods g ON o.goods_id = g.id " +
                        "WHERE o.merchant_id = #{merchantId} AND o.status NOT IN ('待支付', '已取消') " +
                        "GROUP BY o.goods_id, g.name ORDER BY salesCount DESC LIMIT #{limit}")
        List<Map<String, Object>> selectTopProductsByMerchantId(@Param("merchantId") Integer merchantId,
                        @Param("limit") int limit);

        @Select("SELECT g.name as name, COALESCE(SUM(o.num), 0) as salesCount, COALESCE(SUM(o.total_amount), 0) as salesAmount "
                        +
                        "FROM orders o JOIN goods g ON o.goods_id = g.id " +
                        "WHERE o.status NOT IN ('待支付', '已取消') " +
                        "GROUP BY o.goods_id, g.name ORDER BY salesCount DESC LIMIT #{limit}")
        List<Map<String, Object>> selectTopProductsForAdmin(@Param("limit") int limit);

        @Select("SELECT " +
                        "SUM(CASE WHEN status = '待支付' THEN 1 ELSE 0 END) as '待支付', " +
                        "SUM(CASE WHEN status = '待发货' THEN 1 ELSE 0 END) as '待发货', " +
                        "SUM(CASE WHEN status = '已发货' THEN 1 ELSE 0 END) as '已发货', " +
                        "SUM(CASE WHEN status = '已完成' THEN 1 ELSE 0 END) as '已完成', " +
                        "SUM(CASE WHEN status = '已取消' THEN 1 ELSE 0 END) as '已取消' " +
                        "FROM orders")
        Map<String, Object> countOrderStatusForAdmin();

}