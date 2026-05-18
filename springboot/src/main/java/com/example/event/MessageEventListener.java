package com.example.event;

import com.example.service.MessageService;
import com.example.service.EmailService;
import com.example.service.AdminMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Map;

@Slf4j
@Component
public class MessageEventListener {

    @Resource
    private MessageService messageService;
    @Resource
    private EmailService emailService;
    @Resource
    private AdminMessageService adminMessageService;

    @Async
    @EventListener
    public void handleMessageEvent(MessageEvent event) {
        try {
            switch (event.getEventType()) {
                case MessageEventType.USER_REGISTER -> handleUserRegister(event);
                case MessageEventType.MERCHANT_APPLY -> handleMerchantApply(event);
                case MessageEventType.MERCHANT_APPROVED -> handleMerchantApproved(event);
                case MessageEventType.MERCHANT_REJECTED -> handleMerchantRejected(event);
                case MessageEventType.ORDER_PAID -> handleOrderPaid(event);
                case MessageEventType.ORDER_SHIPPED -> handleOrderShipped(event);
                case MessageEventType.ORDER_COMPLETED -> handleOrderCompleted(event);
                case MessageEventType.GOODS_SUBMIT_REVIEW -> handleGoodsSubmitReview(event);
                case MessageEventType.GOODS_APPROVED -> handleGoodsApproved(event);
                case MessageEventType.GOODS_REJECTED -> handleGoodsRejected(event);
                case MessageEventType.INVENTORY_WARNING -> handleInventoryWarning(event);
                case MessageEventType.ANNOUNCEMENT_PUBLISHED -> handleAnnouncementPublished(event);
                case MessageEventType.MERCHANT_BANNED -> handleMerchantBanned(event);
                case MessageEventType.MERCHANT_APPEAL -> handleMerchantAppeal(event);
                case MessageEventType.MERCHANT_UNBANNED -> handleMerchantUnbanned(event);
                case MessageEventType.SETTLEMENT_COMPLETED -> handleSettlementCompleted(event);
                case MessageEventType.WITHDRAWAL_APPLIED -> handleWithdrawalApplied(event);
                case MessageEventType.WITHDRAWAL_APPROVED -> handleWithdrawalApproved(event);
                case MessageEventType.WITHDRAWAL_REJECTED -> handleWithdrawalRejected(event);
                case MessageEventType.MERCHANT_REGISTER_AUDIT -> handleMerchantRegisterAudit(event);
                case MessageEventType.GOODS_AUDIT -> handleGoodsAudit(event);
                case MessageEventType.APPEAL_AUDIT -> handleAppealAudit(event);
                case MessageEventType.NOTICE_AUDIT -> handleNoticeAudit(event);
                case MessageEventType.WITHDRAWAL_AUDIT -> handleWithdrawalAudit(event);
                case MessageEventType.VIP_APPLY_AUDIT -> handleVipApplyAudit(event);
                case MessageEventType.GOODS_MODIFY_AUDIT -> handleGoodsModifyAudit(event);
                default -> log.warn("未知消息事件类型: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("处理消息事件失败: eventType={}, error={}", event.getEventType(), e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getData(MessageEvent event) {
        return (Map<String, Object>) event.getData();
    }

    private void handleUserRegister(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer userId = (Integer) data.get("userId");
        messageService.sendWelcomeMessage(userId);
    }

    private void handleMerchantApply(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String shopName = (String) data.get("shopName");
        messageService.sendMerchantApplyMessage(merchantId, shopName);
    }

    private void handleMerchantApproved(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String email = (String) data.get("email");
        String shopName = (String) data.get("shopName");
        String username = (String) data.get("username");
        messageService.sendMerchantApprovedMessage(merchantId, shopName);
        if (email != null && !email.isEmpty()) {
            emailService.sendApprovalEmail(email, shopName, username);
        }
    }

    private void handleMerchantRejected(MessageEvent event) {
        Map<String, Object> data = getData(event);
        String email = (String) data.get("email");
        String shopName = (String) data.get("shopName");
        String username = (String) data.get("username");
        String reason = (String) data.get("reason");
        if (email != null && !email.isEmpty()) {
            emailService.sendRejectionEmail(email, shopName, username, reason);
        }
    }

    private void handleOrderPaid(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer userId = (Integer) data.get("userId");
        Integer merchantId = (Integer) data.get("merchantId");
        String orderNo = (String) data.get("orderNo");
        String goodsName = (String) data.get("goodsName");
        String amount = (String) data.get("amount");
        messageService.sendOrderPaidToUser(userId, orderNo, goodsName, amount);
        messageService.sendOrderPaidToMerchant(merchantId, orderNo, goodsName);
    }

    private void handleOrderShipped(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer userId = (Integer) data.get("userId");
        String orderNo = (String) data.get("orderNo");
        String goodsName = (String) data.get("goodsName");
        String expressInfo = (String) data.get("expressInfo");
        messageService.sendShipMessage(userId, orderNo, goodsName);
    }

    private void handleOrderCompleted(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String orderNo = (String) data.get("orderNo");
        messageService.sendOrderCompleteToMerchant(merchantId, orderNo);
    }

    private void handleGoodsSubmitReview(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer goodsId = (Integer) data.get("goodsId");
        String goodsName = (String) data.get("goodsName");
        String merchantName = (String) data.get("merchantName");
        messageService.sendGoodsSubmitReviewMessage(goodsId, goodsName, merchantName);
    }

    private void handleGoodsApproved(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String goodsName = (String) data.get("goodsName");
        messageService.sendGoodsReviewMessage(merchantId, goodsName, true, null);
    }

    private void handleGoodsRejected(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String goodsName = (String) data.get("goodsName");
        String reason = (String) data.get("reason");
        messageService.sendGoodsReviewMessage(merchantId, goodsName, false, reason);
    }

    private void handleInventoryWarning(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        Integer goodsId = (Integer) data.get("goodsId");
        String goodsName = (String) data.get("goodsName");
        Integer currentStock = (Integer) data.get("currentStock");
        Integer threshold = (Integer) data.get("threshold");
        messageService.sendInventoryWarningMessage(merchantId, goodsId, goodsName, currentStock, threshold);
    }

    private void handleAnnouncementPublished(MessageEvent event) {
        Map<String, Object> data = getData(event);
        String title = (String) data.get("title");
        String content = (String) data.get("content");
        Integer noticeId = (Integer) data.get("noticeId");
        messageService.sendAnnouncementToAll(title, content, noticeId);
    }

    private void handleMerchantBanned(MessageEvent event) {
        Map<String, Object> data = getData(event);
        String email = (String) data.get("email");
        String shopName = (String) data.get("shopName");
        String username = (String) data.get("username");
        String reason = (String) data.get("reason");
        if (email != null && !email.isEmpty()) {
            emailService.sendBannedEmail(email, shopName, username, reason);
        }
    }

    private void handleMerchantAppeal(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String shopName = (String) data.get("shopName");
        String reason = (String) data.get("reason");
        messageService.sendMerchantAppealMessage(merchantId, shopName, reason);
    }

    private void handleMerchantUnbanned(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String email = (String) data.get("email");
        String shopName = (String) data.get("shopName");
        String username = (String) data.get("username");
        messageService.sendMerchantUnbannedMessage(merchantId, shopName);
        if (email != null && !email.isEmpty()) {
            emailService.sendAppealApprovedEmail(email, shopName, "SELLER");
        }
    }

    private void handleSettlementCompleted(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String orderNo = (String) data.get("orderNo");
        String amount = (String) data.get("amount");
        String goodsName = (String) data.get("goodsName");
        messageService.sendSettlementCompletedMessage(merchantId, orderNo, amount, goodsName);
    }

    private void handleWithdrawalApplied(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String amount = (String) data.get("amount");
        messageService.sendWithdrawalAppliedMessage(merchantId, amount);
    }

    private void handleWithdrawalApproved(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String amount = (String) data.get("amount");
        messageService.sendWithdrawalApprovedMessage(merchantId, amount);
    }

    private void handleWithdrawalRejected(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String amount = (String) data.get("amount");
        String reason = (String) data.get("reason");
        messageService.sendWithdrawalRejectedMessage(merchantId, amount, reason);
    }

    private void handleMerchantRegisterAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String shopName = (String) data.get("shopName");
        String merchantName = (String) data.get("merchantName");
        adminMessageService.sendMerchantRegisterAudit(merchantId, shopName, merchantName);
    }

    private void handleGoodsAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer goodsId = (Integer) data.get("goodsId");
        String goodsName = (String) data.get("goodsName");
        String merchantName = (String) data.get("merchantName");
        Integer merchantId = (Integer) data.get("merchantId");
        adminMessageService.sendGoodsAudit(goodsId, goodsName, merchantName, merchantId);
    }

    private void handleAppealAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer appealId = (Integer) data.get("appealId");
        String userName = (String) data.get("userName");
        String appealType = (String) data.get("appealType");
        adminMessageService.sendAppealAudit(appealId, userName, appealType);
    }

    private void handleNoticeAudit(MessageEvent event) {
        log.info("=== 处理 NOTICE_AUDIT 事件 ===");
        Map<String, Object> data = getData(event);
        Integer noticeId = (Integer) data.get("noticeId");
        String title = (String) data.get("title");
        String merchantName = (String) data.get("merchantName");
        Integer merchantId = (Integer) data.get("merchantId");
        log.info("事件数据: noticeId={}, title={}, merchantName={}, merchantId={}", noticeId, title, merchantName,
                merchantId);
        adminMessageService.sendNoticeAudit(noticeId, title, merchantName, merchantId);
        log.info("✅ NOTICE_AUDIT 事件处理完成");
    }

    private void handleWithdrawalAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer withdrawalId = (Integer) data.get("withdrawalId");
        String merchantName = (String) data.get("merchantName");
        String amount = (String) data.get("amount");
        Integer merchantId = (Integer) data.get("merchantId");
        adminMessageService.sendWithdrawalAudit(withdrawalId, merchantName, amount, merchantId);
    }

    private void handleVipApplyAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer merchantId = (Integer) data.get("merchantId");
        String merchantName = (String) data.get("merchantName");
        String vipLevel = (String) data.get("vipLevel");
        String amount = (String) data.get("amount");
        adminMessageService.sendVipApplyAudit(merchantId, merchantName, vipLevel, amount);
    }

    private void handleGoodsModifyAudit(MessageEvent event) {
        Map<String, Object> data = getData(event);
        Integer goodsId = (Integer) data.get("goodsId");
        String goodsName = (String) data.get("goodsName");
        String merchantName = (String) data.get("merchantName");
        Integer merchantId = (Integer) data.get("merchantId");
        String modifyType = (String) data.get("modifyType");
        adminMessageService.sendGoodsModifyAudit(goodsId, goodsName, merchantName, merchantId, modifyType);
    }
}
