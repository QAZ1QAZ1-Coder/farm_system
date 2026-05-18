package com.example.mapper;

import com.example.entity.AdminOrderListVO;
import com.example.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdminOrderMapper {

    List<AdminOrderListVO> selectOrderList(Map<String, Object> params);

    int countOrderList(Map<String, Object> params);

    Orders selectOrderDetailById(@Param("id") Integer id);

    int updateOrderStatus(Map<String, Object> params);

    int updateOrderCancelType(@Param("id") Integer id, @Param("cancelType") String cancelType);
}
