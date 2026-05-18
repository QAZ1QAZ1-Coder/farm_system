package com.example.controller;

import com.example.common.Result;
import com.example.entity.WithdrawalRecord;
import com.example.service.WithdrawalService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchant/withdrawal")
public class MerchantWithdrawalController {

    @Resource
    private WithdrawalService withdrawalService;

    @GetMapping("/balance")
    public Result getBalance(@RequestAttribute("userId") Integer merchantId) {
        try {
            Map<String, Object> balance = withdrawalService.getMerchantBalance(merchantId);
            return Result.success(balance);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取余额失败: " + e.getMessage());
        }
    }

    @PostMapping("/apply")
    public Result applyWithdrawal(@RequestBody WithdrawalRecord record,
            @RequestAttribute("userId") Integer merchantId) {
        try {
            Map<String, Object> result = withdrawalService.applyWithdrawal(merchantId, record);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage() != null ? e.getMessage() : "提现申请失败");
        }
    }

    @GetMapping("/list")
    public Result getWithdrawals(@RequestAttribute("userId") Integer merchantId) {
        try {
            List<WithdrawalRecord> list = withdrawalService.getMerchantWithdrawals(merchantId);
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取提现记录失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{id}")
    public Result getDetail(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        try {
            WithdrawalRecord record = withdrawalService.getById(id);
            if (record == null || !record.getMerchantId().equals(merchantId)) {
                return Result.error("记录不存在");
            }
            return Result.success(record);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取详情失败: " + e.getMessage());
        }
    }
}
