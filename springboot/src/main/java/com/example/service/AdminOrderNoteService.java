package com.example.service;

import com.example.entity.AdminOrderNote;
import com.example.mapper.AdminOrderNoteMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminOrderNoteService {

    @Resource
    private AdminOrderNoteMapper adminOrderNoteMapper;

    public void add(AdminOrderNote note) {
        adminOrderNoteMapper.insert(note);
    }

    public void deleteById(Integer id) {
        adminOrderNoteMapper.deleteById(id);
    }

    public AdminOrderNote selectById(Integer id) {
        return adminOrderNoteMapper.selectById(id);
    }

    public List<AdminOrderNote> selectByOrderId(Integer orderId) {
        return adminOrderNoteMapper.selectByOrderId(orderId);
    }

    public List<AdminOrderNote> selectAll() {
        return adminOrderNoteMapper.selectAll();
    }
}
