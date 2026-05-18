package com.example.controller;

import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Category;
import com.example.entity.Goods;
import com.example.entity.Notice;
import com.example.entity.User;
import com.example.service.AdminService;
import com.example.service.CategoryService;
import com.example.service.GoodsService;
import com.example.service.MessageService;
import com.example.service.NoticeService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);

    @Resource
    private AdminService adminService;
    @Resource
    private UserService userService;
    @Resource
    private GoodsService goodsService;
    @Resource
    private NoticeService noticeService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private MessageService messageService;
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 默认请求接口
     */
    @GetMapping("/")
    public Result hello() {
        return Result.success("欢迎使用助农农产品销售系统");
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account ac = null;
        if ("ADMIN".equals(account.getRole())) {
            ac = adminService.login(account);
        } else {
            ac = userService.login(account);
        }
        return Result.success(ac);
    }

    /**
     * 密码重置接口 - 用于修复登录问题
     */
    @PostMapping("/dev/reset-password")
    public Result resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String newPassword = request.get("password");
        String role = request.getOrDefault("role", "USER");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return Result.error("新密码不能为空");
        }

        String encodedPassword = passwordEncoder.encode(newPassword);

        log.info("【密码重置】用户: {}, 角色: {}, 新密码(明文): {}, 加密后: {}",
                username, role, newPassword, encodedPassword);

        try {
            if ("ADMIN".equals(role)) {
                userService.resetAdminPassword(username, encodedPassword);
            } else if ("MERCHANT".equals(role)) {
                userService.resetMerchantPassword(username, encodedPassword);
            } else {
                userService.resetUserPassword(username, encodedPassword);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("message", "密码重置成功");
            result.put("username", username);
            result.put("encodedPassword", encodedPassword);

            log.info("【密码重置】成功！请使用 用户名: {} / 密码: {} 登录", username, newPassword);

            return Result.success(result);
        } catch (Exception e) {
            log.error("【密码重置】失败: {}", e.getMessage());
            return Result.error("密码重置失败: " + e.getMessage());
        }
    }

    /**
     * 批量重置所有密码 - 用户:123 商家:123456 管理员:123
     */
    @PostMapping("/dev/reset-all-passwords")
    public Result resetAllPasswords() {
        log.info("========== 开始批量重置所有密码 ==========");
        
        Map<String, Object> result = new HashMap<>();
        int userCount = 0;
        int merchantCount = 0;
        int adminCount = 0;
        
        try {
            // 重置所有用户密码为 123
            String userPassword = "123";
            String userEncoded = passwordEncoder.encode(userPassword);
            userCount = userService.resetAllUserPasswords(userEncoded);
            log.info("用户密码重置完成: {} 条记录, 密码: {}", userCount, userPassword);
            
            // 重置所有商家密码为 123456
            String merchantPassword = "123456";
            String merchantEncoded = passwordEncoder.encode(merchantPassword);
            merchantCount = userService.resetAllMerchantPasswords(merchantEncoded);
            log.info("商家密码重置完成: {} 条记录, 密码: {}", merchantCount, merchantPassword);
            
            // 重置所有管理员密码为 123
            String adminPassword = "123";
            String adminEncoded = passwordEncoder.encode(adminPassword);
            adminCount = userService.resetAllAdminPasswords(adminEncoded);
            log.info("管理员密码重置完成: {} 条记录, 密码: {}", adminCount, adminPassword);
            
            result.put("success", true);
            result.put("message", "批量重置成功");
            result.put("userCount", userCount);
            result.put("merchantCount", merchantCount);
            result.put("adminCount", adminCount);
            result.put("userPassword", userPassword);
            result.put("merchantPassword", merchantPassword);
            result.put("adminPassword", adminPassword);
            
            log.info("========== 批量重置完成 ==========");
            log.info("用户: {} 条, 密码: {}", userCount, userPassword);
            log.info("商家: {} 条, 密码: {}", merchantCount, merchantPassword);
            log.info("管理员: {} 条, 密码: {}", adminCount, adminPassword);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量重置失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return Result.error("批量重置失败: " + e.getMessage());
        }
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        userService.register(user);
        // 注册成功后发送欢迎消息
        try {
            messageService.sendWelcomeMessage(user.getId());
        } catch (Exception e) {
            // 欢迎消息发送失败不影响注册流程
            log.warn("发送欢迎消息失败: {}", e.getMessage());
        }
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if ("ADMIN".equals(account.getRole())) {
            adminService.updatePassword(account);
        } else {
            userService.updatePassword(account);
        }
        return Result.success();
    }

    /**
     * 获取首页数据 - 小程序专用
     */
    @GetMapping("/home/data")
    public Result getHomeData() {
        Map<String, Object> data = new HashMap<>();

        try {
            // 获取热门商品（前6个）
            Goods goodsQuery = new Goods();
            List<Goods> allGoods = goodsService.selectAll(goodsQuery);
            if (allGoods.size() > 6) {
                allGoods = allGoods.subList(0, 6);
            }
            data.put("hotProducts", allGoods);

            // 获取系统公告（按时间倒序）
            Notice noticeQuery = new Notice();
            List<Notice> notices = noticeService.selectAll(noticeQuery);
            data.put("notices", notices);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取首页数据失败");
        }
    }

    /**
     * 获取商品分类 - 小程序专用
     */
    @GetMapping("/categories")
    public Result getCategories() {
        java.util.List<Category> categories = categoryService.selectActiveCategories();
        return Result.success(categories);
    }
}