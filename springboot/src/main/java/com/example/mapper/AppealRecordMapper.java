package com.example.mapper;

import com.example.entity.AppealRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 申诉记录 Mapper 接口
 */
@Mapper
public interface AppealRecordMapper {

    /**
     * 新增申诉记录
     */
    int insert(AppealRecord appealRecord);

    /**
     * 根据ID查询
     */
    AppealRecord selectById(Integer id);

    /**
     * 查询所有申诉记录（支持状态和角色类型筛选）
     */
    List<AppealRecord> selectAll(@Param("status") String status, @Param("roleType") String roleType);

    /**
     * 查询待处理申诉数量
     */
    int countPending();

    /**
     * 更新申诉状态和管理员回复
     */
    int updateStatus(@Param("id") Integer id, @Param("status") String status, @Param("replyContent") String replyContent);
}
