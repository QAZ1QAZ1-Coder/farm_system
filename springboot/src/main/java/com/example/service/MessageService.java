package com.example.service;

import com.example.entity.Message;
import com.example.entity.MessageVO;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

public interface MessageService {

        void add(Message message);

        void deleteById(Integer id);

        void updateById(Message message);

        Message selectById(Integer id);

        List<Message> selectAll(Message message);

        PageInfo<Message> selectPage(Message message, Integer pageNum, Integer pageSize);

        void markAsRead(Integer id);

        void markAllAsRead(Integer receiverId, String receiverType);

        int countUnread(Integer receiverId, String receiverType);

        int countUnreadByType(Integer receiverId, String receiverType, String type);

        PageInfo<MessageVO> selectUserMessages(Integer userId, String type, Integer pageNum, Integer pageSize);

        MessageVO getMessageDetail(Integer id, Integer userId);

        void userDeleteById(Integer id, Integer userId);

        void userMarkAsRead(Integer id, Integer userId);

        void userMarkAllAsRead(Integer userId);

        void merchantDeleteById(Integer id, Integer merchantId);

        // ========== 事件驱动的消息发送方法 ==========

        void sendWelcomeMessage(Integer userId);

        void sendMerchantApplyMessage(Integer merchantId, String shopName);

        void sendMerchantApprovedMessage(Integer merchantId, String shopName);

        void sendOrderPaidToUser(Integer userId, String orderNo, String goodsName, String amount);

        void sendOrderPaidToMerchant(Integer merchantId, String orderNo, String goodsName);

        void sendShipMessage(Integer userId, String orderNo, String goodsName);

        void sendOrderCompleteToMerchant(Integer merchantId, String orderNo);

        void sendGoodsSubmitReviewMessage(Integer goodsId, String goodsName, String merchantName);

        void sendGoodsReviewMessage(Integer merchantId, String goodsName, boolean approved, String reason);

        void sendInventoryWarningMessage(Integer merchantId, Integer goodsId, String goodsName, Integer currentStock,
                        Integer threshold);

        void sendAnnouncementToAll(String title, String content, Integer noticeId);

        void sendMerchantAppealMessage(Integer merchantId, String shopName, String reason);

        void sendUserAppealMessage(Integer userId, String username, String reason);

        void sendMerchantUnbannedMessage(Integer merchantId, String shopName);

        // ========== 兼容旧方法 ==========
        void sendOrderMessage(Integer userId, String orderNo);

        void sendOrderCompleteMessage(Integer userId, String orderNo);

        void sendUnbanMessage(Integer userId);

        void sendNoticeToAllUsers(String title, String content, Integer noticeId);

        void sendAnnouncement(String title, String content, String receiverType);

        // ========== 分类未读统计 ==========
        Map<String, Integer> countUnreadByCategories(Integer receiverId, String receiverType);

        // ========== 结算与提现消息 ==========
        void sendSettlementCompletedMessage(Integer merchantId, String orderNo, String amount, String goodsName);

        void sendWithdrawalAppliedMessage(Integer merchantId, String amount);

        void sendWithdrawalApprovedMessage(Integer merchantId, String amount);

        void sendWithdrawalRejectedMessage(Integer merchantId, String amount, String reason);

        // ========== 退款消息 ==========
        void sendRefundSuccessToUser(Integer userId, String orderNo, String goodsName, String amount);

        void sendRefundApplyToMerchant(Integer merchantId, String orderNo, String goodsName, String reason,
                        boolean autoApproved);

        // ========== 平台活动与商家消息 ==========
        void sendActivityToAll(String title, String content, String actionUrl);

        void sendMerchantMessage(Integer merchantId, String title, String content, String actionUrl);

        void sendActivityToUsers(String title, String content, String actionUrl, String targetGroup);

        void sendMerchantMessageToFollowers(Integer merchantId, String title, String content, String actionUrl);
}
