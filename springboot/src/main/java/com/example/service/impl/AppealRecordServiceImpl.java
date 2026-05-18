package com.example.service.impl;

import com.example.entity.AppealRecord;
import com.example.entity.Merchant;
import com.example.entity.User;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.exception.CustomException;
import com.example.mapper.AppealRecordMapper;
import com.example.mapper.MerchantMapper;
import com.example.mapper.UserMapper;
import com.example.service.AppealRecordService;
import com.example.service.EmailService;
import com.example.service.MessageService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 申诉记录 Service 实现类
 */
@Service
public class AppealRecordServiceImpl implements AppealRecordService {

    private static final Logger log = LoggerFactory.getLogger(AppealRecordServiceImpl.class);

    @Resource
    private AppealRecordMapper appealRecordMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private EmailService emailService;

    @Resource
    private MessageService messageService;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    /**
     * 提交申诉
     */
    @Override
    public void submitAppeal(AppealRecord appealRecord) {
        // 校验必填字段
        if (appealRecord.getUserId() == null) {
            throw new CustomException("用户ID不能为空");
        }
        if (appealRecord.getRoleType() == null || appealRecord.getRoleType().trim().isEmpty()) {
            throw new CustomException("角色类型不能为空");
        }
        if (appealRecord.getAppealReason() == null || appealRecord.getAppealReason().trim().isEmpty()) {
            throw new CustomException("申诉原因不能为空");
        }
        if (appealRecord.getAppealReason().trim().length() < 10) {
            throw new CustomException("申诉原因至少需要10个字");
        }

        // 校验账号是否确实被封禁
        String roleType = appealRecord.getRoleType();
        if ("USER".equals(roleType)) {
            User user = userMapper.selectById(appealRecord.getUserId());
            if (user == null) {
                throw new CustomException("用户不存在");
            }
            if (!Boolean.TRUE.equals(user.getIsDisabled())) {
                throw new CustomException("您的账号未被封禁，无需申诉");
            }
            // 自动填充封禁原因和用户名
            appealRecord.setBanReason(user.getBanReason());
            if (appealRecord.getUsername() == null || appealRecord.getUsername().trim().isEmpty()) {
                appealRecord.setUsername(user.getUsername());
            }
        } else if ("SELLER".equals(roleType)) {
            Merchant merchant = merchantMapper.findById(appealRecord.getUserId());
            if (merchant == null) {
                throw new CustomException("商家不存在");
            }
            if (!"DISABLED".equalsIgnoreCase(merchant.getStatus())) {
                throw new CustomException("您的账号未被封禁，无需申诉");
            }
            // 自动填充封禁原因和用户名
            appealRecord.setBanReason(merchant.getDisableReason());
            if (appealRecord.getUsername() == null || appealRecord.getUsername().trim().isEmpty()) {
                appealRecord.setUsername(merchant.getUsername());
            }
        } else {
            throw new CustomException("无效的角色类型");
        }

        appealRecordMapper.insert(appealRecord);

        try {
            String appealType = "USER".equals(roleType) ? "用户" : "商家";
            String displayName = appealRecord.getDisplayName() != null ? appealRecord.getDisplayName()
                    : appealRecord.getUsername();

            messageEventPublisher.publish(MessageEventType.APPEAL_AUDIT, java.util.Map.of(
                    "appealId", appealRecord.getId(),
                    "userName", displayName,
                    "appealType", appealType));
            log.info("申诉审核消息已发送: appealId={}, userName={}, type={}", appealRecord.getId(), displayName, appealType);
        } catch (Exception e) {
            log.error("发送申诉审核消息失败: {}", e.getMessage(), e);
        }

        try {
            if ("USER".equals(roleType)) {
                messageService.sendUserAppealMessage(
                        appealRecord.getUserId(),
                        appealRecord.getUsername(),
                        appealRecord.getAppealReason());
            } else if ("SELLER".equals(roleType)) {
                String shopName = appealRecord.getDisplayName() != null ? appealRecord.getDisplayName()
                        : appealRecord.getUsername();
                messageService.sendMerchantAppealMessage(
                        appealRecord.getUserId(),
                        shopName,
                        appealRecord.getAppealReason());
            }
        } catch (Exception e) {
            log.error("⚠️ 发送申诉消息通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 查询申诉列表
     */
    @Override
    public List<AppealRecord> listAppeals(String status, String roleType) {
        return appealRecordMapper.selectAll(status, roleType);
    }

    /**
     * 查询待处理申诉数量
     */
    @Override
    public int countPending() {
        return appealRecordMapper.countPending();
    }

    /**
     * 审核申诉（同意/拒绝）
     * 同意时自动恢复账号状态并发送邮件通知
     */
    @Override
    @Transactional
    public void reviewAppeal(Integer id, String status, String replyContent) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new CustomException("无效的审核状态");
        }

        AppealRecord record = appealRecordMapper.selectById(id);
        if (record == null) {
            throw new CustomException("申诉记录不存在");
        }
        if (!"PENDING".equals(record.getStatus())) {
            throw new CustomException("该申诉已处理，请勿重复操作");
        }

        // 更新申诉状态
        appealRecordMapper.updateStatus(id, status, replyContent);

        // 如果同意，自动恢复账号状态
        if ("APPROVED".equals(status)) {
            if ("USER".equals(record.getRoleType())) {
                // 恢复用户状态
                userMapper.updateDisableStatus(record.getUserId(), false, null);
            } else if ("SELLER".equals(record.getRoleType())) {
                // 恢复商家状态
                merchantMapper.updateStatus(record.getUserId(), "NORMAL", null, null);
            }
        }

        // 发送邮件通知
        try {
            String email = record.getContactEmail(); // 优先使用申诉表单中的联系邮箱
            String name = record.getDisplayName() != null ? record.getDisplayName() : record.getUsername();

            // 如果申诉表单中没有邮箱，则从用户/商家表中获取
            if (email == null || email.trim().isEmpty()) {
                if ("USER".equals(record.getRoleType())) {
                    User user = userMapper.selectById(record.getUserId());
                    if (user != null) {
                        email = user.getEmail();
                        name = user.getName() != null ? user.getName() : user.getUsername();
                    }
                } else if ("SELLER".equals(record.getRoleType())) {
                    Merchant merchant = merchantMapper.findById(record.getUserId());
                    if (merchant != null) {
                        email = merchant.getEmail();
                        name = merchant.getShopName();
                    }
                }
            }

            if (email != null && !email.trim().isEmpty()) {
                log.debug("📧 准备发送申诉审核邮件到: {}", email);
                if ("APPROVED".equals(status)) {
                    emailService.sendAppealApprovedEmail(email, name, record.getRoleType());
                } else {
                    emailService.sendAppealRejectedEmail(email, name, record.getRoleType(), replyContent);
                }
                log.info("✅ 申诉审核邮件发送成功");
            } else {
                log.warn("⚠️ 未找到有效的邮箱地址，跳过邮件发送");
            }
        } catch (Exception e) {
            log.error("❌ 发送申诉审核邮件失败: {}", e.getMessage(), e);
        }
    }
}
