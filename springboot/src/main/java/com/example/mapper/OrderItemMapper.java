package com.example.mapper;

import com.example.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderItemMapper {
    
    int insert(OrderItem item);
    
    int batchInsert(@Param("list") List<OrderItem> items);
    
    int deleteById(@Param("id") Integer id);
    
    int deleteByOrderId(@Param("orderId") Integer orderId);
    
    OrderItem selectById(@Param("id") Integer id);
    
    List<OrderItem> selectByOrderId(@Param("orderId") Integer orderId);
    
    List<OrderItem> selectByOrderNo(@Param("orderNo") String orderNo);
}
