package com.example.controller;

import com.example.common.Result;
import com.example.entity.Orders;
import com.example.service.OrdersService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统公告前端操作接口
 **/
@RestController
@RequestMapping("/orders")
public class OrdersController {
    @Resource
    private OrdersService ordersService;

    /**
     * 新增
     */

    // 第二步：接收前端请求，参数绑定
    @PostMapping("/add")
    public Result add(@RequestBody Orders orders) {
        // 1. 接收前端传来的JSON数据 调用业务层处理
        ordersService.add(orders);
        return Result.success();
    }

    @PostMapping("/addFromCart")
    public Result addFromCart(@RequestBody Orders orders) {
        ordersService.addFromCart(orders);
        return Result.success();
    }

    @PostMapping("/addFromDirect")
    public Result addFromDirect(@RequestBody Orders orders) {
        Integer orderId = ordersService.addFromDirect(orders);
        return Result.success(orderId);
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ordersService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    // 第三步：接收前端请求，参数绑定
    @PutMapping("/update")
    public Result updateById(@RequestBody Orders orders) {
        ordersService.updateById(orders);
        return Result.success();// 返回成功响应
    }

    /**
     * 根据id查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Orders orders = ordersService.selectById(id);
        return Result.success(orders);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Orders orders) {
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orders> page = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 支付成功
     */
    @PostMapping("/paySuccess/{id}")
    public Result paySuccess(@PathVariable Integer id) {
        ordersService.paySuccess(id);
        return Result.success();
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    public Result pay(@RequestBody Orders orders) {
        ordersService.pay(orders);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result cancelOrder(@PathVariable Integer id) {
        ordersService.cancelOrder(id);
        return Result.success();
    }

    /**
     * 处理超时订单（定时任务调用）
     */
    @PostMapping("/processExpired")
    public Result processExpiredOrders() {
        ordersService.processExpiredOrders();
        return Result.success();
    }

    /**
     * 申请退款
     */
    @PostMapping("/applyRefund")
    public Result applyRefund(@RequestBody Orders orders) {
        ordersService.applyRefund(orders);
        return Result.success();
    }

    /**
     * 取消退款申请
     */
    @PutMapping("/cancelRefund/{id}")
    public Result cancelRefund(@PathVariable Integer id) {
        ordersService.cancelRefund(id);
        return Result.success();
    }

    /**
     * 管理员审核退款
     */
    @PutMapping("/auditRefund")
    public Result auditRefund(@RequestBody Orders orders) {
        ordersService.auditRefund(orders);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PutMapping("/confirmReceipt/{id}")
    public Result confirmReceipt(@PathVariable Integer id) {
        ordersService.confirmReceipt(id);
        return Result.success();
    }

    /**
     * 发货
     */
    @PutMapping("/deliver/{id}")
    public Result deliver(@PathVariable Integer id) {
        ordersService.deliver(id);
        return Result.success();
    }

    /**
     * 查询待审核退款订单
     */
    @GetMapping("/refundOrders")
    public Result selectRefundOrders() {
        List<Orders> list = ordersService.selectRefundOrders();
        return Result.success(list);
    }
}