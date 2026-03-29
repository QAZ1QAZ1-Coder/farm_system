package com.example.mapper;

import com.example.entity.Orders;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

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
    @Select("select * from orders where order_no = #{orderNo}")
    List<Orders> selectByOrderNo(String orderNo);

    /**
     * 查询待审核退款订单
     */
    @Select("select * from orders where refund_status = '待审核'")
    List<Orders> selectRefundOrders();

}