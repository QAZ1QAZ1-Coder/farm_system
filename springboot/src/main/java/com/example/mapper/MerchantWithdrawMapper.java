package com.example.mapper;

import com.example.entity.MerchantWithdraw;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 商家提现申请Mapper
 */
@Mapper
public interface MerchantWithdrawMapper {
    /**
     * 根据商家ID获取提现申请列表
     */
    List<MerchantWithdraw> getByMerchantId(Integer merchantId);

    /**
     * 创建提现申请
     */
    int create(MerchantWithdraw withdraw);

    /**
     * 更新提现状态
     */
    int updateStatus(Integer id, String status, String failReason);

    /**
     * 根据ID获取提现申请
     */
    MerchantWithdraw getById(Integer id);

    /**
     * 获取所有提现申请（管理员用）
     */
    List<MerchantWithdraw> getAll();

    /**
     * 根据状态获取提现申请列表
     */
    List<MerchantWithdraw> getByStatus(String status);
}
