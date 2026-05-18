package com.example.controller;

import com.example.common.Result;
import com.example.entity.Merchant;
import com.example.entity.Orders;
import com.example.service.MerchantService;
import com.example.service.OrdersService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrdersController {
    @Resource
    private OrdersService ordersService;

    @Resource
    private MerchantService merchantService;

    @PostMapping("/add")
    public Result add(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        // 校验商家状态
        if (orders.getMerchantId() != null) {
            Merchant merchant = merchantService.getMerchantById(orders.getMerchantId());
            if (merchant == null || "DISABLED".equals(merchant.getStatus())) {
                return Result.error("403", "该店铺已被平台暂停营业，无法下单");
            }
        }
        orders.setUserId(userId);
        ordersService.add(orders);
        return Result.success();
    }

    @PostMapping("/addFromCart")
    public Result addFromCart(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        // 校验商家状态
        if (orders.getMerchantId() != null) {
            Merchant merchant = merchantService.getMerchantById(orders.getMerchantId());
            if (merchant == null || "DISABLED".equals(merchant.getStatus())) {
                return Result.error("403", "该店铺已被平台暂停营业，无法下单");
            }
        }
        orders.setUserId(userId);
        ordersService.addFromCart(orders);
        return Result.success();
    }

    @PostMapping("/addFromDirect")
    public Result addFromDirect(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        // 校验商家状态
        if (orders.getMerchantId() != null) {
            Merchant merchant = merchantService.getMerchantById(orders.getMerchantId());
            if (merchant == null || "DISABLED".equals(merchant.getStatus())) {
                return Result.error("403", "该店铺已被平台暂停营业，无法下单");
            }
        }
        orders.setUserId(userId);
        Integer orderId = ordersService.addFromDirect(orders);
        return Result.success(orderId);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        ordersService.userDeleteById(id, userId, role);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        Orders existOrder = ordersService.selectById(orders.getId());
        if (existOrder == null) {
            return Result.error("订单不存在");
        }
        
        if (!existOrder.getUserId().equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权修改他人订单");
        }
        
        ordersService.updateById(orders);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        Orders orders = ordersService.selectById(id);
        if (orders == null) {
            return Result.error("订单不存在");
        }
        
        if (!orders.getUserId().equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权查看他人订单");
        }
        
        return Result.success(orders);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Orders orders, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role) && !"ADMIN".equals(role)) {
            Integer userId = (Integer) request.getAttribute("userId");
            if (userId != null) {
                orders.setUserId(userId);
            }
            orders.setUserDeleted(0);
        }
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role) && !"ADMIN".equals(role)) {
            Integer userId = (Integer) request.getAttribute("userId");
            if (userId != null) {
                orders.setUserId(userId);
            }
            orders.setUserDeleted(0);
        }
        PageInfo<Orders> page = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(page);
    }

    @PostMapping("/paySuccess/{id}")
    public Result paySuccess(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        ordersService.paySuccess(id, userId);
        return Result.success();
    }

    @PostMapping("/pay")
    public Result pay(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        ordersService.pay(orders, userId);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    public Result cancelOrder(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        ordersService.cancelOrder(id, userId);
        return Result.success();
    }

    @PostMapping("/processExpired")
    public Result processExpiredOrders() {
        ordersService.processExpiredOrders();
        return Result.success();
    }

    @PostMapping("/applyRefund")
    public Result applyRefund(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        orders.setUserId(userId);
        ordersService.applyRefund(orders);
        return Result.success();
    }

    @PutMapping("/cancelRefund/{id}")
    public Result cancelRefund(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        ordersService.cancelRefund(id, userId);
        return Result.success();
    }

    @PutMapping("/auditRefund")
    public Result auditRefund(@RequestBody Orders orders, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Integer userId = (Integer) request.getAttribute("userId");

        if (userId == null) {
            return Result.error("请先登录");
        }

        boolean isAdmin = "ADMIN".equals(role) || "admin".equals(role);
        boolean isMerchant = "MERCHANT".equals(role) || "merchant".equals(role);

        if (!isAdmin && !isMerchant) {
            return Result.error("无权操作，仅管理员或商家可审核退款申请");
        }

        ordersService.auditRefund(orders, userId, isAdmin);
        return Result.success();
    }


    @PutMapping("/confirmReceipt/{id}")
    public Result confirmReceipt(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        ordersService.confirmReceipt(id, userId);
        return Result.success();
    }

    @PutMapping("/deliver/{id}")
    public Result deliver(@PathVariable Integer id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Integer userId = (Integer) request.getAttribute("userId");
        ordersService.deliver(id, userId, role);
        return Result.success();
    }

    @GetMapping("/selectRefundOrders")
    public Result selectRefundOrders(@RequestParam Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role) && !"ADMIN".equals(role) && !userId.equals(currentUserId)) {
            return Result.error("无权查看他人订单");
        }
        List<Orders> list = ordersService.selectRefundOrdersByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectByOrderNo/{orderNo}")
    public Result selectByOrderNo(@PathVariable String orderNo) {
        List<Orders> list = ordersService.selectByOrderNo(orderNo);
        return Result.success(list);
    }

    @GetMapping("/statistics/{userId}")
    public Result getOrderStatistics(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role) && !"ADMIN".equals(role) && !userId.equals(currentUserId)) {
            return Result.error("无权查看他人统计");
        }
        java.util.Map<String, Integer> stats = ordersService.getOrderStatistics(userId);
        return Result.success(stats);
    }

    @PutMapping("/updateAddress")
    public Result updateAddress(@RequestBody Orders orders, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        ordersService.updateAddress(orders, userId);
        return Result.success();
    }

    @PostMapping("/fixMerchantIds")
    public Result fixMissingMerchantIds() {
        ordersService.fixMissingMerchantIds();
        return Result.success("订单merchantId修复完成");
    }
}
