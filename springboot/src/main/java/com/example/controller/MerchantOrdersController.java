package com.example.controller;

import com.example.common.Result;
import com.example.entity.Orders;
import com.example.service.OrdersService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家订单管理接口（补充功能）
 **/
@RestController
@RequestMapping({ "/merchant/orderManage", "/merchant/orders" })
public class MerchantOrdersController {
    @Resource
    private OrdersService ordersService;

    /**
     * 商家查询自己的订单（分页查询）
     */
    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestAttribute("userId") Integer merchantId) {
        orders.setMerchantId(merchantId);
        PageInfo<Orders> page = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 商家查询所有订单
     */
    @GetMapping("/selectAll")
    public Result selectAll(Orders orders, @RequestAttribute("userId") Integer merchantId) {
        orders.setMerchantId(merchantId);
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    /**
     * 根据id查询订单详情
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        Orders orders = ordersService.selectById(id);
        if (orders != null && !orders.getMerchantId().equals(merchantId)) {
            return Result.error("无权访问该订单");
        }
        return Result.success(orders);
    }

    /**
     * 商家根据订单号查询订单商品列表
     */
    @GetMapping("/selectByOrderNo/{orderNo}")
    public Result selectByOrderNo(@PathVariable String orderNo, @RequestAttribute("userId") Integer merchantId) {
        List<Orders> list = ordersService.selectByOrderNo(orderNo);
        if (list != null && !list.isEmpty()) {
            for (Orders order : list) {
                if (!order.getMerchantId().equals(merchantId)) {
                    return Result.error("无权访问该订单");
                }
            }
        }
        return Result.success(list);
    }

    /**
     * 商家发货
     */
    @PutMapping("/deliver/{id}")
    public Result deliver(@PathVariable Integer id,
            @RequestAttribute("userId") Integer merchantId,
            @RequestAttribute("role") String role,
            @RequestBody(required = false) java.util.Map<String, Object> params) {
        Orders orders = ordersService.selectById(id);
        if (orders == null) {
            return Result.error("订单不存在");
        }
        if (!java.util.Objects.equals(orders.getMerchantId(), merchantId)) {
            return Result.error("无权操作该订单");
        }

        ordersService.deliver(id, merchantId, role);
        return Result.success();
    }

    /**
     * 商家修改订单收货地址
     */
    @PutMapping("/updateAddress")
    public Result updateAddress(@RequestBody Orders orders, @RequestAttribute("userId") Integer merchantId) {
        Orders existingOrder = ordersService.selectById(orders.getId());
        if (existingOrder == null) {
            return Result.error("订单不存在");
        }
        if (!existingOrder.getMerchantId().equals(merchantId)) {
            return Result.error("无权操作该订单");
        }
        ordersService.updateAddressForMerchant(orders);
        return Result.success();
    }

    /**
     * 统计商家各状态订单数量
     */
    @GetMapping("/statistics")
    public Result getOrderStatistics(@RequestAttribute("userId") Integer merchantId) {
        java.util.Map<String, Object> stats = ordersService.getMerchantOrderStatistics(merchantId);
        return Result.success(stats);
    }
}
