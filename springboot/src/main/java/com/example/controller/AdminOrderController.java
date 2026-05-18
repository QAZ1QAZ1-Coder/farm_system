package com.example.controller;

import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.AdminOrderDetailVO;
import com.example.entity.AdminOrderListVO;
import com.example.entity.AdminOrderNote;
import com.example.service.AdminOrderService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Resource
    private AdminOrderService adminOrderService;

    @GetMapping
    public Result selectOrderList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String shopName,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String buyerName,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        System.out.println("\n========== AdminOrderController.selectOrderList ==========");
        System.out.println("buyerName参数: [" + buyerName + "]");
        System.out.println("orderNo参数: [" + orderNo + "]");
        System.out.println("=======================================================");
        PageInfo<AdminOrderListVO> page = adminOrderService.selectOrderList(
                status, shopName, startTime, endTime, orderNo, buyerName, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/debug/users")
    public Result debugUsers() {
        java.util.List<java.util.Map<String, Object>> users = adminOrderMapper.debugQueryUsers();
        return Result.success(users);
    }

    @GetMapping("/{id}")
    public Result selectOrderDetail(@PathVariable Integer id) {
        AdminOrderDetailVO detail = adminOrderService.selectOrderDetail(id);
        return Result.success(detail);
    }

    @PostMapping("/{id}/refund")
    public Result refundOrder(@PathVariable Integer id, HttpServletRequest request) {
        Admin admin = getCurrentAdmin(request);
        adminOrderService.refundOrder(id, admin.getId(), admin.getName());
        return Result.success("退款成功");
    }

    @PutMapping("/{id}/cancel")
    public Result cancelOrder(@PathVariable Integer id, HttpServletRequest request) {
        Admin admin = getCurrentAdmin(request);
        adminOrderService.cancelOrder(id, admin.getId(), admin.getName());
        return Result.success("取消订单成功");
    }

    @PostMapping("/{id}/notes")
    public Result addNote(@PathVariable Integer id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        String content = body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("备注内容不能为空");
        }
        Admin admin = getCurrentAdmin(request);
        adminOrderService.addNote(id, admin.getId(), content.trim());
        return Result.success("添加备注成功");
    }

    @GetMapping("/{id}/notes")
    public Result getNotes(@PathVariable Integer id) {
        List<AdminOrderNote> notes = adminOrderService.getNotes(id);
        return Result.success(notes);
    }

    @DeleteMapping("/notes/{noteId}")
    public Result deleteNote(@PathVariable Integer noteId) {
        adminOrderService.deleteNote(noteId);
        return Result.success("删除备注成功");
    }

    private Admin getCurrentAdmin(HttpServletRequest request) {
        Admin admin = new Admin();
        Object userId = request.getAttribute("userId");
        Object username = request.getAttribute("username");
        Object role = request.getAttribute("role");

        if (userId != null) {
            admin.setId(Integer.parseInt(userId.toString()));
        }
        if (username != null) {
            admin.setName(username.toString());
            admin.setUsername(username.toString());
        }
        if (role != null) {
            admin.setRole(role.toString());
        }

        return admin;
    }
}
