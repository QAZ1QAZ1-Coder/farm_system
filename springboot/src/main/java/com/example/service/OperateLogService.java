package com.example.service;

import com.example.entity.OperateLog;
import com.example.mapper.OperateLogMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperateLogService {

    @Resource
    private OperateLogMapper operateLogMapper;

    public void add(OperateLog log) {
        operateLogMapper.insert(log);
    }

    public OperateLog selectById(Integer id) {
        return operateLogMapper.selectById(id);
    }

    public List<OperateLog> selectByOrderId(Integer orderId) {
        return operateLogMapper.selectByOrderId(orderId);
    }

    public List<OperateLog> selectByAdminId(Integer adminId) {
        return operateLogMapper.selectByAdminId(adminId);
    }

    public List<OperateLog> selectAll() {
        return operateLogMapper.selectAll();
    }
}
