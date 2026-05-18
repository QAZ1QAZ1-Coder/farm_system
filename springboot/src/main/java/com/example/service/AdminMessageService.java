package com.example.service;

import com.example.entity.Admin;
import com.example.entity.Message;
import com.example.mapper.MessageMapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AdminMessageService {

    private static final Logger log = LoggerFactory.getLogger(AdminMessageService.class);

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private AdminService adminService;

    private void sendToAllAdmins(Message template) {
        log.info("=== sendToAllAdmins 被调用 === title={}, type={}", template.getTitle(), template.getType());
        List<Admin> admins = adminService.selectAll(new Admin());
        log.info("查询到 {} 个管理员", admins != null ? admins.size() : 0);
        if (admins == null || admins.isEmpty()) {
            log.warn("没有找到管理员，使用默认管理员ID=1");
            Message message = new Message();
            message.setTitle(template.getTitle());
            message.setContent(template.getContent());
            message.setType(template.getType());
            message.setSenderId(0);
            message.setSenderType("SYSTEM");
            message.setSenderName("系统");
            message.setReceiverId(1);
            message.setReceiverType("ADMIN");
            message.setRelatedId(template.getRelatedId());
            message.setRelatedType(template.getRelatedType());
            message.setActionUrl(template.getActionUrl());
            message.setIsRead(0);
            message.setPriority(template.getPriority());
            message.setSendType("SYSTEM");
            message.setCreateTime(new Date());
            message.setIsDeleted(0);
            int result = messageMapper.insert(message);
            log.info("消息插入结果: {}, messageId={}", result > 0 ? "成功" : "失败", message.getId());
        } else {
            for (Admin admin : admins) {
                log.info("发送消息给管理员: id={}, name={}", admin.getId(), admin.getName());
                Message message = new Message();
                message.setTitle(template.getTitle());
                message.setContent(template.getContent());
                message.setType(template.getType());
                message.setSenderId(0);
                message.setSenderType("SYSTEM");
                message.setSenderName("系统");
                message.setReceiverId(admin.getId());
                message.setReceiverType("ADMIN");
                message.setRelatedId(template.getRelatedId());
                message.setRelatedType(template.getRelatedType());
                message.setActionUrl(template.getActionUrl());
                message.setIsRead(0);
                message.setPriority(template.getPriority());
                message.setSendType("SYSTEM");
                message.setCreateTime(new Date());
                message.setIsDeleted(0);
                int result = messageMapper.insert(message);
                log.info("消息插入结果: {}, messageId={}", result > 0 ? "成功" : "失败", message.getId());
            }
        }
        log.info("✅ sendToAllAdmins 完成");
    }

    public void sendMerchantRegisterAudit(Integer merchantId, String shopName, String merchantName) {
        String title = "新商家注册申请";
        String content = String.format("商家【%s】提交了入驻申请，店铺名称：%s，请及时审核。", merchantName, shopName);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("MERCHANT_AUDIT");
        template.setRelatedId(merchantId);
        template.setRelatedType("MERCHANT_REGISTER");
        template.setActionUrl("/admin/merchantAudit");
        template.setPriority(1);

        sendToAllAdmins(template);
    }

    public void sendGoodsAudit(Integer goodsId, String goodsName, String merchantName, Integer merchantId) {
        String title = "新商品上架申请";
        String content = String.format("商家【%s】提交了商品【%s】的上架申请，请及时审核。", merchantName, goodsName);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("GOODS_AUDIT");
        template.setRelatedId(goodsId);
        template.setRelatedType("GOODS");
        template.setActionUrl("/admin/goodsAudit?id=" + goodsId);
        template.setPriority(1);

        sendToAllAdmins(template);
    }

    public void sendAppealAudit(Integer appealId, String userName, String appealType) {
        String title = "新申诉申请";
        String content = String.format("用户【%s】提交了%s申诉，请及时处理。", userName, appealType);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("APPEAL");
        template.setRelatedId(appealId);
        template.setRelatedType("APPEAL");
        template.setActionUrl("/admin/appeal?id=" + appealId);
        template.setPriority(2);

        sendToAllAdmins(template);
    }

    public void sendNoticeAudit(Integer noticeId, String title, String merchantName, Integer merchantId) {
        log.info("=== sendNoticeAudit 被调用 === noticeId={}, title={}, merchantName={}, merchantId={}",
                noticeId, title, merchantName, merchantId);
        String msgTitle = "新公告审核申请";
        String content = String.format("商家【%s】提交了公告【%s】的发布申请，请及时审核。", merchantName, title);
        log.info("消息内容: title={}, content={}", msgTitle, content);

        Message template = new Message();
        template.setTitle(msgTitle);
        template.setContent(content);
        template.setType("NOTICE");
        template.setRelatedId(noticeId);
        template.setRelatedType("NOTICE");
        template.setActionUrl("/admin/notice?id=" + noticeId);
        template.setPriority(1);

        sendToAllAdmins(template);
    }

    public void sendWithdrawalAudit(Integer withdrawalId, String merchantName, String amount, Integer merchantId) {
        String title = "新提现申请";
        String content = String.format("商家【%s】申请提现 %s 元，请及时审核。", merchantName, amount);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("WITHDRAWAL");
        template.setRelatedId(withdrawalId);
        template.setRelatedType("WITHDRAWAL");
        template.setActionUrl("/admin/financial");
        template.setPriority(2);

        sendToAllAdmins(template);
    }

    public void sendVipApplyAudit(Integer merchantId, String merchantName, String vipLevel, String amount) {
        String title = "新VIP申请";
        String content = String.format("商家【%s】申请开通VIP%s，金额：%s 元，请及时审核。", merchantName, vipLevel, amount);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("VIP_APPLY");
        template.setRelatedId(merchantId);
        template.setRelatedType("VIP_APPLY");
        template.setActionUrl("/admin/vipAudit?merchantId=" + merchantId);
        template.setPriority(1);

        sendToAllAdmins(template);
    }

    public void sendGoodsModifyAudit(Integer goodsId, String goodsName, String merchantName, Integer merchantId,
            String modifyType) {
        String title = "商品修改审核";
        String content = String.format("商家【%s】申请修改商品【%s】的%s信息，请及时审核。", merchantName, goodsName, modifyType);

        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("GOODS_MODIFY");
        template.setRelatedId(goodsId);
        template.setRelatedType("GOODS_MODIFY");
        template.setActionUrl("/admin/goodsAudit?id=" + goodsId);
        template.setPriority(1);

        sendToAllAdmins(template);
    }

    public void sendSystemAlert(String title, String content, String alertType) {
        Message template = new Message();
        template.setTitle(title);
        template.setContent(content);
        template.setType("SYSTEM");
        template.setRelatedId(0);
        template.setRelatedType(alertType);
        template.setActionUrl(null);
        template.setPriority(3);

        sendToAllAdmins(template);
    }
}
