package com.example.mapper;

import com.example.entity.OperateLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OperateLogMapper {
    
    int insert(OperateLog log);
    
    OperateLog selectById(@Param("id") Integer id);
    
    List<OperateLog> selectByOrderId(@Param("orderId") Integer orderId);
    
    List<OperateLog> selectByAdminId(@Param("adminId") Integer adminId);
    
    List<OperateLog> selectAll();
}
