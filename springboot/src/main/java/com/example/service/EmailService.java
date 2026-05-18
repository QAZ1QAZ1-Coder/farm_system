package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendApprovalEmail(String toEmail, String shopName, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【禾作计划】商家入驻申请审核通过通知");
            message.setText("尊敬的 " + username + "：\n\n" +
                    "恭喜！您提交的店铺「" + shopName + "」入驻申请已审核通过。\n\n" +
                    "您现在可以使用您的账号登录系统开始经营了。\n\n" +
                    "如有任何问题，请联系客服。\n\n" +
                    "祝您生意兴隆！\n\n" +
                    "—— 禾作计划管理团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("发送审核通过邮件失败: {}", e.getMessage());
        }
    }

    @Async
    public void sendRejectionEmail(String toEmail, String shopName, String username, String rejectReason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【禾作计划】商家入驻申请审核未通过通知");
            message.setText("尊敬的 " + username + "：\n\n" +
                    "很遗憾地通知您，您提交的店铺「" + shopName + "」入驻申请未能通过审核。\n\n" +
                    "未通过原因：" + rejectReason + "\n\n" +
                    "修改建议：请检查您提交的资质材料是否完整、真实有效，确认无误后可重新提交申请。\n\n" +
                    "如有任何疑问，请联系客服。\n\n" +
                    "感谢您对禾作计划的关注与支持！\n\n" +
                    "—— 禾作计划管理团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("发送审核拒绝邮件失败: {}", e.getMessage());
        }
    }

    @Async
    public void sendBannedEmail(String toEmail, String shopName, String username, String reason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【禾作计划】店铺封禁通知");
            message.setText("尊敬的 " + username + "：\n\n" +
                    "很遗憾地通知您，您的店铺「" + shopName + "」因违反平台规定已被封禁。\n\n" +
                    "封禁原因：" + (reason != null ? reason : "违反平台运营规范") + "\n\n" +
                    "如您对封禁有异议，可通过以下方式联系我们：\n" +
                    "- 客服邮箱：support@hezuoplan.com\n" +
                    "- 申诉入口：登录系统后提交解封申诉\n\n" +
                    "我们将尽快为您处理。\n\n" +
                    "—— 禾作计划管理团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("发送店铺封禁邮件失败: {}", e.getMessage());
        }
    }

    @Async
    public void sendAppealApprovedEmail(String toEmail, String name, String roleType) {
        try {
            String roleLabel = "SELLER".equals(roleType) ? "商家" : "用户";
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【禾作计划】账号申诉审核通过通知");
            message.setText("尊敬的 " + name + "：\n\n" +
                    "您的" + roleLabel + "账号申诉已通过审核，账号已恢复正常使用。\n\n" +
                    "请遵守平台规范，共同维护良好的交易环境。\n\n" +
                    "如有任何问题，请联系客服。\n\n" +
                    "—— 禾作计划管理团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("发送申诉通过邮件失败: {}", e.getMessage());
        }
    }

    @Async
    public void sendAppealRejectedEmail(String toEmail, String name, String roleType, String replyContent) {
        try {
            String roleLabel = "SELLER".equals(roleType) ? "商家" : "用户";
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【禾作计划】账号申诉审核未通过通知");
            message.setText("尊敬的 " + name + "：\n\n" +
                    "很遗憾地通知您，您的" + roleLabel + "账号申诉未通过审核。\n\n" +
                    "管理员回复：" + (replyContent != null ? replyContent : "无") + "\n\n" +
                    "请遵守平台规范，如有疑问请联系客服。\n\n" +
                    "—— 禾作计划管理团队");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("发送申诉拒绝邮件失败: {}", e.getMessage());
        }
    }
}
