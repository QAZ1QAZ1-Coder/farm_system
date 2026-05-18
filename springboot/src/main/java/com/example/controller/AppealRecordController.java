package com.example.controller;

import com.example.common.Result;
import com.example.entity.AppealRecord;
import com.example.entity.Merchant;
import com.example.entity.User;
import com.example.mapper.MerchantMapper;
import com.example.mapper.UserMapper;
import com.example.service.AppealRecordService;
import com.example.service.EmailService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 申诉记录 Controller
 * 提供用户/商家提交申诉、管理员审核申诉的接口
 */
@RestController
@RequestMapping("/appeal")
public class AppealRecordController {

    private static final Logger log = LoggerFactory.getLogger(AppealRecordController.class);

    @Resource
    private AppealRecordService appealRecordService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private EmailService emailService;

    /**
     * 用户/商家通过用户名提交申诉（无需登录）
     * POST /appeal/submit
     * 参数：username, roleType(USER/SELLER), appealReason, contactPhone, contactEmail
     */
    @PostMapping("/submit")
    public Result submit(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String roleType = params.get("roleType");
        String appealReason = params.get("appealReason");
        String contactPhone = params.get("contactPhone");
        String contactEmail = params.get("contactEmail");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (roleType == null || roleType.trim().isEmpty()) {
            return Result.error("角色类型不能为空");
        }
        if (appealReason == null || appealReason.trim().isEmpty()) {
            return Result.error("申诉原因不能为空");
        }
        if (appealReason.trim().length() < 10) {
            return Result.error("申诉原因至少需要10个字");
        }

        try {
            AppealRecord appealRecord = new AppealRecord();
            appealRecord.setRoleType(roleType.trim());
            appealRecord.setAppealReason(appealReason.trim());
            appealRecord.setContactPhone(contactPhone != null ? contactPhone.trim() : null);
            appealRecord.setContactEmail(contactEmail != null ? contactEmail.trim() : null);

            if ("USER".equals(roleType)) {
                User user = userMapper.findByUsername(username.trim());
                if (user == null) {
                    return Result.error("用户不存在");
                }
                if (!Boolean.TRUE.equals(user.getIsDisabled())) {
                    return Result.error("您的账号未被封禁，无需申诉");
                }
                appealRecord.setUserId(user.getId());
                appealRecord.setUsername(user.getUsername());
                appealRecord.setDisplayName(user.getUsername());
                appealRecord.setBanReason(user.getBanReason());
            } else if ("SELLER".equals(roleType)) {
                List<Merchant> merchants = merchantMapper.findByUsername(username.trim());
                if (merchants == null || merchants.isEmpty()) {
                    return Result.error("商家不存在");
                }
                Merchant merchant = merchants.get(0);
                if (!"DISABLED".equalsIgnoreCase(merchant.getStatus())) {
                    return Result.error("您的账号未被封禁，无需申诉");
                }
                appealRecord.setUserId(merchant.getId());
                appealRecord.setUsername(merchant.getUsername());
                appealRecord.setDisplayName(
                        merchant.getShopName() != null ? merchant.getShopName() : merchant.getUsername());
                appealRecord.setBanReason(merchant.getDisableReason());
            } else {
                return Result.error("无效的角色类型");
            }

            appealRecordService.submitAppeal(appealRecord);
            return Result.success("申诉已提交成功，请耐心等待管理员审核");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户/商家提交申诉（需要登录，有userId）
     * POST /appeal/add
     */
    @PostMapping("/add")
    public Result add(@RequestBody AppealRecord appealRecord) {
        try {
            appealRecordService.submitAppeal(appealRecord);
            return Result.success("申诉已提交成功，请耐心等待管理员审核");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 测试邮件发送（用于诊断邮件配置问题）
     * GET /appeal/test-email?to=xxx@qq.com
     */
    @GetMapping("/test-email")
    public Result testEmail(@RequestParam String to) {
        try {
            log.debug("=== 开始测试邮件发送 === 收件人: {}", to);

            // 同步发送测试邮件
            emailService.sendApprovalEmail(to, "测试店铺", "测试用户");

            String result = "邮件测试已发送，收件人: " + to + "，请检查邮箱";
            log.info("✅ 邮件测试完成");
            return Result.success(result);
        } catch (Exception e) {
            log.error("❌ 邮件测试失败: {}", e.getMessage(), e);
            return Result.error("邮件测试失败: " + e.getMessage());
        }
    }

    /**
     * 管理员查看申诉列表
     * GET /appeal/admin/list
     * 支持状态筛选和角色类型筛选
     */
    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(required = false) String status,
            @RequestParam(required = false) String roleType) {
        try {
            List<AppealRecord> list = appealRecordService.listAppeals(status, roleType);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询申诉列表失败: " + e.getMessage());
        }
    }

    /**
     * 管理员查看待处理申诉数量
     * GET /appeal/admin/pending-count
     */
    @GetMapping("/admin/pending-count")
    public Result pendingCount() {
        try {
            int count = appealRecordService.countPending();
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("查询失败");
        }
    }

    /**
     * 管理员审核申诉
     * PUT /appeal/admin/review
     * 参数：id, status(APPROVED/REJECTED), replyContent
     */
    @PutMapping("/admin/review")
    public Result review(@RequestBody Map<String, String> params) {
        String idStr = params.get("id");
        String status = params.get("status");
        String replyContent = params.get("replyContent");

        if (idStr == null || idStr.trim().isEmpty()) {
            return Result.error("申诉ID不能为空");
        }
        if (status == null || (!"APPROVED".equals(status) && !"REJECTED".equals(status))) {
            return Result.error("无效的审核状态");
        }

        try {
            Integer id = Integer.parseInt(idStr);
            appealRecordService.reviewAppeal(id, status, replyContent);

            if ("APPROVED".equals(status)) {
                return Result.success("已通过申诉，账号已自动解封");
            } else {
                return Result.success("已驳回申诉");
            }
        } catch (NumberFormatException e) {
            return Result.error("申诉ID格式不正确");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
