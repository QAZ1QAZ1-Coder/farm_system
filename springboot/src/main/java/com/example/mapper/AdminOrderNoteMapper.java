package com.example.mapper;

import com.example.entity.AdminOrderNote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminOrderNoteMapper {
    
    int insert(AdminOrderNote note);
    
    int deleteById(@Param("id") Integer id);
    
    AdminOrderNote selectById(@Param("id") Integer id);
    
    List<AdminOrderNote> selectByOrderId(@Param("orderId") Integer orderId);
    
    List<AdminOrderNote> selectAll();
}
