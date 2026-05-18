package com.example.controller;

import com.example.common.Result;
import com.example.entity.VipOrder;
import com.example.service.VipOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/seller/vip")
public class VipController {

    @Autowired
    private VipOrderService vipOrderService;

    @PostMapping("/create")
    public Result createVipOrder(@RequestAttribute("userId") Integer sellerId,
            @RequestBody Map<String, String> params) {
        String payType = params.get("payType");
        String vipType = params.get("vipType");
        if (payType == null || payType.isEmpty()) {
            return Result.error("请选择支付方式");
        }
        if (vipType == null || vipType.isEmpty()) {
            return Result.error("请选择会员套餐");
        }
        try {
            Map<String, Object> result = vipOrderService.createVipOrder(sellerId, payType, vipType);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/pay/{vipOrderId}")
    public Result simulatePay(@RequestAttribute("userId") Integer sellerId,
            @PathVariable Integer vipOrderId,
            @RequestBody(required = false) Map<String, String> params) {
        String payMethod = params != null ? params.get("payMethod") : null;
        try {
            vipOrderService.simulatePay(vipOrderId, sellerId, payMethod);
            return Result.success("支付成功，会员已开通");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result getVipInfo(@RequestAttribute("userId") Integer sellerId) {
        try {
            Map<String, Object> info = vipOrderService.getVipInfo(sellerId);
            return Result.success(info);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/unpaid-orders")
    public Result getUnpaidOrders(@RequestAttribute("userId") Integer sellerId) {
        try {
            List<VipOrder> unpaidOrders = vipOrderService.getUnpaidOrders(sellerId);
            LocalDateTime now = LocalDateTime.now();
            List<Map<String, Object>> result = unpaidOrders.stream().map(order -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", order.getId());
                item.put("orderNo", order.getOrderNo());
                item.put("amount", order.getAmount());
                item.put("vipType", order.getVipType());
                item.put("createTime", order.getCreateTime().toString());

                long remainingSeconds = ChronoUnit.SECONDS.between(now, order.getCreateTime().plusMinutes(30));
                item.put("remainingSeconds", Math.max(0, remainingSeconds));
                item.put("expired", remainingSeconds <= 0);
                return item;
            }).toList();
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取未支付订单失败");
        }
    }
}
