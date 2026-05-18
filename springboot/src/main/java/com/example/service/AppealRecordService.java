package com.example.service;

import com.example.entity.AppealRecord;

import java.util.List;

/**
 * 申诉记录 Service 接口
 */
public interface AppealRecordService {

    /**
     * 提交申诉
     */
    void submitAppeal(AppealRecord appealRecord);

    /**
     * 查询申诉列表（支持状态和角色类型筛选）
     */
    List<AppealRecord> listAppeals(String status, String roleType);

    /**
     * 查询待处理申诉数量
     */
    int countPending();

    /**
     * 审核申诉（同意/拒绝）
     * 同意时自动恢复账号状态
     */
    void reviewAppeal(Integer id, String status, String replyContent);
}
