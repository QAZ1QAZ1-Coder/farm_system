package com.example.controller;

import com.example.common.Result;
import com.example.entity.Message;
import com.example.entity.MessageVO;
import com.example.service.MessageService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Resource
    private MessageService messageService;

    // ==================== 通用接口 ====================

    @PostMapping("/add")
    public Result add(@RequestBody Message message) {
        messageService.add(message);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        messageService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Message message) {
        messageService.updateById(message);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Message message = messageService.selectById(id);
        return Result.success(message);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Message message) {
        List<Message> list = messageService.selectAll(message);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Message message,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Message> page = messageService.selectPage(message, pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/markRead/{id}")
    public Result markAsRead(@PathVariable Integer id) {
        messageService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/markAllRead")
    public Result markAllAsRead(@RequestBody Map<String, Object> params) {
        Integer receiverId = (Integer) params.get("receiverId");
        String receiverType = (String) params.get("receiverType");
        messageService.markAllAsRead(receiverId, receiverType);
        return Result.success();
    }

    @GetMapping("/unreadCount")
    public Result unreadCount(@RequestParam Integer receiverId, @RequestParam String receiverType) {
        int count = messageService.countUnread(receiverId, receiverType);
        return Result.success(count);
    }

    // ==================== 用户端接口 ====================

    @GetMapping("/user/list")
    public Result userList(@RequestAttribute("userId") Integer userId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<MessageVO> page = messageService.selectUserMessages(userId, type, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/user/unreadCount")
    public Result userUnreadCount(@RequestAttribute("userId") Integer userId) {
        int count = messageService.countUnread(userId, "USER");
        return Result.success(count);
    }

    @GetMapping("/user/unreadCategories")
    public Result userUnreadCategories(@RequestAttribute("userId") Integer userId) {
        Map<String, Integer> result = messageService.countUnreadByCategories(userId, "USER");
        return Result.success(result);
    }

    @GetMapping("/user/detail/{id}")
    public Result userMessageDetail(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        MessageVO vo = messageService.getMessageDetail(id, userId);
        if (vo == null)
            return Result.error("消息不存在或无权查看");
        messageService.userMarkAsRead(id, userId);
        return Result.success(vo);
    }

    @PutMapping("/user/markRead/{id}")
    public Result userMarkAsRead(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        messageService.userMarkAsRead(id, userId);
        return Result.success();
    }

    @PutMapping("/user/markAllRead")
    public Result userMarkAllRead(@RequestAttribute("userId") Integer userId) {
        messageService.userMarkAllAsRead(userId);
        return Result.success();
    }

    @DeleteMapping("/user/delete/{id}")
    public Result userDeleteMessage(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        messageService.userDeleteById(id, userId);
        return Result.success();
    }

    // ==================== 商家端接口 ====================

    @GetMapping("/merchant/list")
    public Result merchantList(@RequestAttribute("userId") Integer merchantId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Message message = new Message();
        message.setReceiverId(merchantId);
        message.setReceiverType("MERCHANT");
        if (type != null && !type.isEmpty())
            message.setType(type);
        if (isRead != null)
            message.setIsRead(isRead);
        PageInfo<Message> page = messageService.selectPage(message, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/merchant/unreadCount")
    public Result merchantUnreadCount(@RequestAttribute("userId") Integer merchantId) {
        int count = messageService.countUnread(merchantId, "MERCHANT");
        return Result.success(count);
    }

    @GetMapping("/merchant/unreadCategories")
    public Result merchantUnreadCategories(@RequestAttribute("userId") Integer merchantId) {
        Map<String, Integer> result = messageService.countUnreadByCategories(merchantId, "MERCHANT");
        return Result.success(result);
    }

    @PutMapping("/merchant/markRead/{id}")
    public Result merchantMarkAsRead(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        Message msg = messageService.selectById(id);
        if (msg != null && msg.getReceiverId().equals(merchantId))
            messageService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/merchant/markAllRead")
    public Result merchantMarkAllRead(@RequestAttribute("userId") Integer merchantId) {
        messageService.markAllAsRead(merchantId, "MERCHANT");
        return Result.success();
    }

    @DeleteMapping("/merchant/delete/{id}")
    public Result merchantDeleteMessage(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        messageService.merchantDeleteById(id, merchantId);
        return Result.success();
    }

    // ==================== 管理员端接口 ====================

    @GetMapping("/admin/list")
    public Result adminList(@RequestAttribute("userId") Integer adminId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Message message = new Message();
        message.setReceiverId(adminId);
        message.setReceiverType("ADMIN");
        if (type != null && !type.isEmpty()) {
            if ("GOODS_AUDIT".equals(type)) {
                message.setTypeList(java.util.Arrays.asList("GOODS_AUDIT", "GOODS_MODIFY"));
            } else {
                message.setType(type);
            }
        }
        if (isRead != null)
            message.setIsRead(isRead);
        PageInfo<Message> page = messageService.selectPage(message, pageNum, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getList());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @GetMapping("/admin/unreadCount")
    public Result adminUnreadCount(@RequestAttribute("userId") Integer adminId) {
        int count = messageService.countUnread(adminId, "ADMIN");
        return Result.success(count);
    }

    @GetMapping("/admin/unreadCategories")
    public Result adminUnreadCategories(@RequestAttribute("userId") Integer adminId) {
        Map<String, Integer> result = messageService.countUnreadByCategories(adminId, "ADMIN");
        return Result.success(result);
    }

    @PutMapping("/admin/markRead/{id}")
    public Result adminMarkAsRead(@PathVariable Integer id, @RequestAttribute("userId") Integer adminId) {
        Message msg = messageService.selectById(id);
        if (msg != null && msg.getReceiverId().equals(adminId) && "ADMIN".equals(msg.getReceiverType()))
            messageService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/admin/markAllRead")
    public Result adminMarkAllRead(@RequestAttribute("userId") Integer adminId) {
        messageService.markAllAsRead(adminId, "ADMIN");
        return Result.success();
    }

    @DeleteMapping("/admin/delete/{id}")
    public Result adminDeleteMessage(@PathVariable Integer id, @RequestAttribute("userId") Integer adminId) {
        Message msg = messageService.selectById(id);
        if (msg != null && msg.getReceiverId().equals(adminId) && "ADMIN".equals(msg.getReceiverType()))
            messageService.deleteById(id);
        return Result.success();
    }

    // ==================== 公告发送接口 ====================

    @PostMapping("/announcement")
    public Result sendAnnouncement(@RequestBody Map<String, String> params) {
        String title = params.get("title");
        String content = params.get("content");
        String receiverType = params.getOrDefault("receiverType", "ALL");
        messageService.sendAnnouncement(title, content, receiverType);
        return Result.success();
    }

    // ==================== 平台活动接口 ====================

    @PostMapping("/admin/activity")
    public Result sendActivity(@RequestBody Map<String, String> params) {
        String title = params.get("title");
        String content = params.get("content");
        String actionUrl = params.getOrDefault("actionUrl", "/buy");
        String targetGroup = params.getOrDefault("targetGroup", "ALL");

        if (title == null || title.trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        messageService.sendActivityToUsers(title, content, actionUrl, targetGroup);
        return Result.success();
    }

    // ==================== 商家消息推送接口 ====================

    @PostMapping("/merchant/push")
    public Result merchantPushMessage(@RequestBody Map<String, String> params,
            @RequestAttribute("userId") Integer merchantId) {
        String title = params.get("title");
        String content = params.get("content");
        String actionUrl = params.getOrDefault("actionUrl", "/buy");
        if (title == null || title.trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            return Result.error("内容不能为空");
        }
        messageService.sendMerchantMessage(merchantId, title, content, actionUrl);
        return Result.success();
    }
}
