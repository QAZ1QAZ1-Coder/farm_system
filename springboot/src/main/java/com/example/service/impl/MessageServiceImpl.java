package com.example.service.impl;

import com.example.entity.GoodsStockWarning;
import com.example.entity.Message;
import com.example.entity.MessageVO;
import com.example.entity.User;
import com.example.enums.MessageType;
import com.example.mapper.GoodsStockWarningMapper;
import com.example.mapper.MessageMapper;
import com.example.mapper.MerchantMapper;
import com.example.mapper.UserMapper;
import com.example.service.MessageService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private GoodsStockWarningMapper stockWarningMapper;

    @Override
    public void add(Message message) {
        if (message.getIsRead() == null)
            message.setIsRead(0);
        if (message.getIsDeleted() == null)
            message.setIsDeleted(0);
        if (message.getPriority() == null)
            message.setPriority(0);
        if (message.getSendType() == null)
            message.setSendType("SITE");
        messageMapper.insert(message);
    }

    @Override
    public void deleteById(Integer id) {
        messageMapper.deleteById(id);
    }

    @Override
    public void updateById(Message message) {
        messageMapper.updateById(message);
    }

    @Override
    public Message selectById(Integer id) {
        return messageMapper.selectById(id);
    }

    @Override
    public List<Message> selectAll(Message message) {
        return messageMapper.selectAll(message);
    }

    @Override
    public PageInfo<Message> selectPage(Message message, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return PageInfo.of(messageMapper.selectAll(message));
    }

    @Override
    public void markAsRead(Integer id) {
        messageMapper.markAsRead(id);
    }

    @Override
    public void markAllAsRead(Integer receiverId, String receiverType) {
        messageMapper.markAllAsRead(receiverId, receiverType);
    }

    @Override
    public int countUnread(Integer receiverId, String receiverType) {
        return messageMapper.countUnread(receiverId, receiverType);
    }

    @Override
    public int countUnreadByType(Integer receiverId, String receiverType, String type) {
        return messageMapper.countUnreadByType(receiverId, receiverType, type);
    }

    @Override
    public PageInfo<MessageVO> selectUserMessages(Integer userId, String type, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Message query = new Message();
        query.setReceiverId(userId);
        query.setReceiverType("USER");
        if (type != null && !type.isEmpty())
            query.setType(type);
        List<Message> list = messageMapper.selectAll(query);
        PageInfo<Message> page = PageInfo.of(list);
        List<MessageVO> voList = new ArrayList<>();
        for (Message msg : page.getList())
            voList.add(convertToVO(msg));
        PageInfo<MessageVO> result = new PageInfo<>();
        result.setList(voList);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getPageNum());
        result.setPageSize(page.getPageSize());
        result.setPages(page.getPages());
        result.setHasNextPage(page.isHasNextPage());
        result.setHasPreviousPage(page.isHasPreviousPage());
        return result;
    }

    @Override
    public MessageVO getMessageDetail(Integer id, Integer userId) {
        Message message = messageMapper.selectById(id);
        if (message == null || !userId.equals(message.getReceiverId()))
            return null;
        return convertToVO(message);
    }

    @Override
    public void userDeleteById(Integer id, Integer userId) {
        Message message = messageMapper.selectById(id);
        if (message != null && userId.equals(message.getReceiverId()))
            messageMapper.deleteById(id);
    }

    @Override
    public void userMarkAsRead(Integer id, Integer userId) {
        Message message = messageMapper.selectById(id);
        if (message != null && userId.equals(message.getReceiverId()))
            messageMapper.markAsRead(id);
    }

    @Override
    public void userMarkAllAsRead(Integer userId) {
        messageMapper.markAllAsRead(userId, "USER");
    }

    @Override
    public void merchantDeleteById(Integer id, Integer merchantId) {
        Message message = messageMapper.selectById(id);
        if (message != null && merchantId.equals(message.getReceiverId())
                && "MERCHANT".equals(message.getReceiverType())) {
            messageMapper.deleteById(id);
        }
    }

    // ==================== 事件驱动的消息发送 ====================

    @Override
    public void sendWelcomeMessage(Integer userId) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("禾作计划");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.SYSTEM.getCode());
        msg.setTitle("欢迎加入禾作计划");
        msg.setContent("欢迎您注册成为禾作计划的用户！在这里您可以购买新鲜优质的农产品，享受从田间到餐桌的直供服务。快去浏览心仪的商品吧！");
        msg.setActionUrl("/buy");
        msg.setIsRead(0);
        msg.setPriority(0);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送欢迎消息给用户: userId={}", userId);
    }

    @Override
    public void sendMerchantApplyMessage(Integer merchantId, String shopName) {
        // 发送给所有管理员
        List<User> admins = userMapper.selectAll(new User());
        for (User admin : admins) {
            if (!"ADMIN".equals(admin.getRole()))
                continue;
            Message msg = new Message();
            msg.setSenderType("SYSTEM");
            msg.setSenderName("系统");
            msg.setReceiverId(admin.getId());
            msg.setReceiverType("ADMIN");
            msg.setType(MessageType.MERCHANT_AUDIT.getCode());
            msg.setTitle("新的商家入驻申请");
            msg.setContent("商家「" + shopName + "」提交了入驻申请，请尽快审核。");
            msg.setActionUrl("/admin/merchant");
            msg.setRelatedId(merchantId);
            msg.setRelatedType("MERCHANT");
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messageMapper.insert(msg);
        }
        log.info("已发送商家入驻申请消息: merchantId={}, shopName={}", merchantId, shopName);
    }

    @Override
    public void sendMerchantApprovedMessage(Integer merchantId, String shopName) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("平台");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.SHOP.getCode());
        msg.setTitle("店铺审核已通过");
        msg.setContent("恭喜！您提交的店铺「" + shopName + "」入驻申请已审核通过。您现在可以登录系统开始经营了！");
        msg.setActionUrl("/merchant/home");
        msg.setRelatedId(merchantId);
        msg.setRelatedType("MERCHANT");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送商家审核通过消息: merchantId={}", merchantId);
    }

    @Override
    public void sendOrderPaidToUser(Integer userId, String orderNo, String goodsName, String amount) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("下单成功");
        msg.setContent("您的订单「" + orderNo + "」已提交成功！商品：" + goodsName + "，支付金额：¥" + amount + "。请等待商家发货。");
        msg.setActionUrl("/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送下单成功消息给用户: userId={}, orderNo={}", userId, orderNo);
    }

    @Override
    public void sendOrderPaidToMerchant(Integer merchantId, String orderNo, String goodsName) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("收到新订单");
        msg.setContent("您收到一个新订单！订单号：" + orderNo + "，商品：" + goodsName + "。请及时处理发货。");
        msg.setActionUrl("/merchant/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送新订单消息给商家: merchantId={}, orderNo={}", merchantId, orderNo);
    }

    @Override
    public void sendShipMessage(Integer userId, String orderNo, String goodsName) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.DELIVERY.getCode());
        msg.setTitle("商品已发货");
        msg.setContent("您的订单「" + orderNo + "」商品「" + goodsName + "」已发货，请注意查收。新鲜农产品即将送达！");
        msg.setActionUrl("/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送发货消息给用户: userId={}, orderNo={}", userId, orderNo);
    }

    @Override
    public void sendOrderCompleteToMerchant(Integer merchantId, String orderNo) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("订单已完成");
        msg.setContent("订单「" + orderNo + "」已被买家确认收货，交易完成。感谢您的用心经营！");
        msg.setActionUrl("/merchant/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(0);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送订单完成消息给商家: merchantId={}, orderNo={}", merchantId, orderNo);
    }

    @Override
    public void sendGoodsSubmitReviewMessage(Integer goodsId, String goodsName, String merchantName) {
        List<User> admins = userMapper.selectAll(new User());
        for (User admin : admins) {
            if (!"ADMIN".equals(admin.getRole()))
                continue;
            Message msg = new Message();
            msg.setSenderType("SYSTEM");
            msg.setSenderName("系统");
            msg.setReceiverId(admin.getId());
            msg.setReceiverType("ADMIN");
            msg.setType(MessageType.GOODS_AUDIT.getCode());
            msg.setTitle("新的商品待审核");
            msg.setContent("商家「" + merchantName + "」提交了商品「" + goodsName + "」的审核申请，请尽快处理。");
            msg.setActionUrl("/admin/goods");
            msg.setRelatedId(goodsId);
            msg.setRelatedType("GOODS");
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messageMapper.insert(msg);
        }
        log.info("已发送商品审核消息给管理员: goodsId={}", goodsId);
    }

    @Override
    public void sendGoodsReviewMessage(Integer merchantId, String goodsName, boolean approved, String reason) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.AUDIT.getCode());
        msg.setIsRead(0);
        msg.setSendType("SITE");
        if (approved) {
            msg.setTitle("商品审核通过");
            msg.setContent("您提交的商品「" + goodsName + "」已通过审核，现已上架销售。祝您生意兴隆！");
            msg.setPriority(0);
        } else {
            msg.setTitle("商品审核未通过");
            msg.setContent("您提交的商品「" + goodsName + "」未通过审核。原因：" + (reason != null ? reason : "不符合平台规范") + "，请修改后重新提交。");
            msg.setPriority(1);
        }
        msg.setActionUrl("/merchant/goods");
        msg.setRelatedType("GOODS");
        messageMapper.insert(msg);
        log.info("已发送商品审核结果消息给商家: merchantId={}, approved={}", merchantId, approved);
    }

    @Override
    public void sendInventoryWarningMessage(Integer merchantId, Integer goodsId, String goodsName, Integer currentStock,
            Integer threshold) {
        // 库存预警去重
        GoodsStockWarning warning = stockWarningMapper.selectByGoodsId(goodsId);
        if (warning != null && warning.getWarningSent() == 1) {
            log.debug("库存预警已发送过，跳过: goodsId={}", goodsId);
            return;
        }

        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.INVENTORY.getCode());
        msg.setTitle("库存预警提醒");
        msg.setContent(
                "您店铺的商品「" + goodsName + "」库存不足！当前库存：" + currentStock + "，低于预警阈值：" + threshold + "。请及时补货，避免影响销售。");
        msg.setActionUrl("/merchant/goods");
        msg.setRelatedId(goodsId);
        msg.setRelatedType("GOODS");
        msg.setIsRead(0);
        msg.setPriority(2);
        msg.setSendType("SITE");
        messageMapper.insert(msg);

        // 标记已发送
        if (warning == null) {
            warning = new GoodsStockWarning();
            warning.setGoodsId(goodsId);
            warning.setMerchantId(merchantId);
            warning.setWarningSent(1);
            stockWarningMapper.insert(warning);
        } else {
            stockWarningMapper.updateSentStatus(goodsId, 1);
        }
        log.info("已发送库存预警消息: merchantId={}, goodsId={}, stock={}", merchantId, goodsId, currentStock);
    }

    @Override
    public void sendAnnouncementToAll(String title, String content, Integer noticeId) {
        // 发送给所有用户
        List<User> allUsers = userMapper.selectAll(new User());
        for (User user : allUsers) {
            if ("ADMIN".equals(user.getRole()))
                continue;
            String receiverType = "MERCHANT".equals(user.getRole()) ? "MERCHANT" : "USER";
            Message msg = new Message();
            msg.setSenderType("SYSTEM");
            msg.setSenderName("平台");
            msg.setReceiverId(user.getId());
            msg.setReceiverType(receiverType);
            msg.setType(MessageType.NOTICE.getCode());
            msg.setTitle("平台公告：" + title);
            msg.setContent(content);
            msg.setRelatedId(noticeId);
            msg.setRelatedType("NOTICE");
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messageMapper.insert(msg);
        }
        log.info("已发送公告消息给所有用户: noticeId={}", noticeId);
    }

    @Override
    public void sendMerchantAppealMessage(Integer merchantId, String shopName, String reason) {
        List<User> admins = userMapper.selectAll(new User());
        for (User admin : admins) {
            if (!"ADMIN".equals(admin.getRole()))
                continue;
            Message msg = new Message();
            msg.setSenderType("SYSTEM");
            msg.setSenderName("系统");
            msg.setReceiverId(admin.getId());
            msg.setReceiverType("ADMIN");
            msg.setType(MessageType.APPEAL.getCode());
            msg.setTitle("新的解封申诉");
            msg.setContent("商家「" + shopName + "」提交了解封申诉。申诉原因：" + (reason != null ? reason : "未填写") + "，请尽快处理。");
            msg.setActionUrl("/admin/appeal");
            msg.setRelatedId(merchantId);
            msg.setRelatedType("MERCHANT");
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messageMapper.insert(msg);
        }
        log.info("已发送商家申诉消息给管理员: merchantId={}", merchantId);
    }

    @Override
    public void sendUserAppealMessage(Integer userId, String username, String reason) {
        List<User> admins = userMapper.selectAll(new User());
        for (User admin : admins) {
            if (!"ADMIN".equals(admin.getRole()))
                continue;
            Message msg = new Message();
            msg.setSenderType("SYSTEM");
            msg.setSenderName("系统");
            msg.setReceiverId(admin.getId());
            msg.setReceiverType("ADMIN");
            msg.setType(MessageType.APPEAL.getCode());
            msg.setTitle("新的用户解封申诉");
            msg.setContent("用户「" + username + "」提交了解封申诉。申诉原因：" + (reason != null ? reason : "未填写") + "，请尽快处理。");
            msg.setActionUrl("/admin/appeal");
            msg.setRelatedId(userId);
            msg.setRelatedType("USER");
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messageMapper.insert(msg);
        }
        log.info("已发送用户申诉消息给管理员: userId={}, username={}", userId, username);
    }

    @Override
    public void sendMerchantUnbannedMessage(Integer merchantId, String shopName) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("平台");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ACCOUNT.getCode());
        msg.setTitle("店铺已恢复正常");
        msg.setContent("您的店铺「" + shopName + "」已解除封禁，现在可以正常登录使用。如有疑问请联系平台客服。");
        msg.setActionUrl("/merchant/home");
        msg.setRelatedId(merchantId);
        msg.setRelatedType("MERCHANT");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送商家解封消息: merchantId={}", merchantId);
    }

    @Override
    public void sendRefundSuccessToUser(Integer userId, String orderNo, String goodsName, String amount) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("退款成功");
        msg.setContent("您的订单「" + orderNo + "」退款申请已处理完成！退款金额：¥" + amount + "，款项将原路返回至您的支付账户，请留意到账通知。");
        msg.setActionUrl("/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送退款成功消息给用户: userId={}, orderNo={}, amount={}", userId, orderNo, amount);
    }

    @Override
    public void sendRefundApplyToMerchant(Integer merchantId, String orderNo, String goodsName, String reason,
            boolean autoApproved) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ORDER.getCode());
        if (autoApproved) {
            msg.setTitle("退款自动处理通知");
            msg.setContent("买家对订单「" + orderNo + "」（商品：" + goodsName + "）申请了退款。由于订单处于待发货状态，平台已自动为您处理退款。" +
                    (reason != null && !reason.isEmpty() ? "退款原因：" + reason + "。" : "") + "该订单已完成退款流程。");
        } else {
            msg.setTitle("收到退款申请");
            msg.setContent("您收到一个退款申请！订单号：" + orderNo + "，商品：" + goodsName
                    + (reason != null && !reason.isEmpty() ? "，退款原因：" + reason : "") + "。请及时处理售后审核。");
        }
        msg.setActionUrl("/merchant/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(autoApproved ? 0 : 1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送退款申请消息给商家: merchantId={}, orderNo={}, autoApproved={}", merchantId, orderNo, autoApproved);
    }

    // ==================== 兼容旧方法 ====================

    @Override
    public void sendOrderMessage(Integer userId, String orderNo) {
        sendOrderPaidToUser(userId, orderNo, "", "");
    }

    @Override
    public void sendOrderCompleteMessage(Integer userId, String orderNo) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("订单已完成");
        msg.setContent("您的订单「" + orderNo + "」已完成，感谢您的支持！欢迎对商品进行评价。");
        msg.setActionUrl("/orders");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(0);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
    }

    @Override
    public void sendUnbanMessage(Integer userId) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(userId);
        msg.setReceiverType("USER");
        msg.setType(MessageType.SYSTEM.getCode());
        msg.setTitle("账号已解封");
        msg.setContent("您的账号已解除封禁，现在可以正常登录使用。如有疑问请联系平台客服。");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
    }

    @Override
    public void sendNoticeToAllUsers(String title, String content, Integer noticeId) {
        sendAnnouncementToAll(title, content, noticeId);
    }

    @Override
    public void sendAnnouncement(String title, String content, String receiverType) {
        Message msg = new Message();
        msg.setTitle(title);
        msg.setContent(content);
        msg.setType(MessageType.NOTICE.getCode());
        msg.setSenderType("SYSTEM");
        msg.setSenderName("平台");
        msg.setReceiverType(receiverType);
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
    }

    // ==================== 分类未读统计 ====================

    @Override
    public Map<String, Integer> countUnreadByCategories(Integer receiverId, String receiverType) {
        Map<String, Integer> result = new LinkedHashMap<>();
        String[] types;
        if ("USER".equals(receiverType)) {
            types = new String[] { "ORDER", "DELIVERY", "NOTICE", "ACTIVITY", "SYSTEM", "ACCOUNT" };
        } else if ("MERCHANT".equals(receiverType)) {
            types = new String[] { "ORDER", "AUDIT", "INVENTORY", "SHOP", "NOTICE", "SYSTEM", "ACCOUNT" };
        } else {
            types = new String[] { "MERCHANT_AUDIT", "GOODS_AUDIT", "APPEAL", "REPORT", "MONITOR", "SYSTEM" };
        }
        int total = 0;
        for (String type : types) {
            int count = messageMapper.countUnreadByType(receiverId, receiverType, type);
            if ("GOODS_AUDIT".equals(type)) {
                int modifyCount = messageMapper.countUnreadByType(receiverId, receiverType, "GOODS_MODIFY");
                count += modifyCount;
            }
            result.put(type, count);
            total += count;
        }
        result.put("ALL", total);
        return result;
    }

    // ==================== VO转换 ====================

    private MessageVO convertToVO(Message message) {
        MessageVO vo = new MessageVO();
        vo.setId(message.getId());
        vo.setTitle(message.getTitle());
        vo.setContent(message.getContent());
        vo.setType(message.getType());
        vo.setSenderId(message.getSenderId());
        vo.setSenderType(message.getSenderType());
        vo.setSenderName(message.getSenderName());
        vo.setReceiverId(message.getReceiverId());
        vo.setReceiverType(message.getReceiverType());
        vo.setRelatedId(message.getRelatedId());
        vo.setRelatedType(message.getRelatedType());
        vo.setActionUrl(message.getActionUrl());
        vo.setIsRead(message.getIsRead());
        vo.setPriority(message.getPriority());
        vo.setSendType(message.getSendType());
        vo.setCreateTime(message.getCreateTime());
        MessageType msgType = MessageType.fromCode(message.getType());
        vo.setTypeDesc(msgType != null ? msgType.getDescription() : "系统通知");
        return vo;
    }

    // ==================== 结算与提现消息 ====================

    @Override
    public void sendSettlementCompletedMessage(Integer merchantId, String orderNo, String amount, String goodsName) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ORDER.getCode());
        msg.setTitle("订单结算成功");
        msg.setContent("订单「" + orderNo + "」已自动结算。商品：" + goodsName + "，结算金额：¥" + amount + "已转入您的账户余额。");
        msg.setActionUrl("/merchant/financial");
        msg.setRelatedType("ORDER");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送结算成功消息给商家: merchantId={}, orderNo={}, amount={}", merchantId, orderNo, amount);
    }

    @Override
    public void sendWithdrawalAppliedMessage(Integer merchantId, String amount) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ACCOUNT.getCode());
        msg.setTitle("提现申请已提交");
        msg.setContent("您的提现申请已提交成功，金额：¥" + amount + "。请等待平台审核，审核通过后将转账至您的银行账户。");
        msg.setActionUrl("/merchant/financial");
        msg.setRelatedType("WITHDRAWAL");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        msg.setCreateTime(new Date());
        msg.setIsDeleted(0);
        messageMapper.insert(msg);
        log.info("✅ 已发送提现申请消息给商家: merchantId={}, amount={}, messageId={}", merchantId, amount, msg.getId());

        try {
            List<User> admins = userMapper.selectAll(new User());
            log.info("查询到 {} 个用户", admins != null ? admins.size() : 0);

            if (admins == null || admins.isEmpty()) {
                log.warn("⚠️ 没有找到管理员用户，尝试使用默认管理员ID=1");
                Message adminMsg = new Message();
                adminMsg.setSenderType("SYSTEM");
                adminMsg.setSenderName("系统");
                adminMsg.setReceiverId(1);
                adminMsg.setReceiverType("ADMIN");
                adminMsg.setType(MessageType.ACCOUNT.getCode());
                adminMsg.setTitle("新的提现申请待审核");
                adminMsg.setContent("商家#" + merchantId + "提交了提现申请，金额：¥" + amount + "，请尽快审核。");
                adminMsg.setActionUrl("/admin/financial");
                adminMsg.setRelatedType("WITHDRAWAL");
                adminMsg.setIsRead(0);
                adminMsg.setPriority(1);
                adminMsg.setSendType("SITE");
                adminMsg.setCreateTime(new Date());
                adminMsg.setIsDeleted(0);
                messageMapper.insert(adminMsg);
                log.info("✅ 已发送提现审核消息给默认管理员: messageId={}", adminMsg.getId());
            } else {
                int adminCount = 0;
                for (User admin : admins) {
                    if (!"ADMIN".equals(admin.getRole()))
                        continue;
                    Message adminMsg = new Message();
                    adminMsg.setSenderType("SYSTEM");
                    adminMsg.setSenderName("系统");
                    adminMsg.setReceiverId(admin.getId());
                    adminMsg.setReceiverType("ADMIN");
                    adminMsg.setType(MessageType.ACCOUNT.getCode());
                    adminMsg.setTitle("新的提现申请待审核");
                    adminMsg.setContent("商家#" + merchantId + "提交了提现申请，金额：¥" + amount + "，请尽快审核。");
                    adminMsg.setActionUrl("/admin/financial");
                    adminMsg.setRelatedType("WITHDRAWAL");
                    adminMsg.setIsRead(0);
                    adminMsg.setPriority(1);
                    adminMsg.setSendType("SITE");
                    adminMsg.setCreateTime(new Date());
                    adminMsg.setIsDeleted(0);
                    messageMapper.insert(adminMsg);
                    adminCount++;
                    log.info("✅ 已发送提现审核消息给管理员: adminId={}, messageId={}", admin.getId(), adminMsg.getId());
                }
                log.info("✅ 共发送提现审核消息给 {} 个管理员", adminCount);
            }
        } catch (Exception e) {
            log.error("❌ 发送提现审核消息给管理员失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void sendWithdrawalApprovedMessage(Integer merchantId, String amount) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ACCOUNT.getCode());
        msg.setTitle("提现申请已通过");
        msg.setContent("您的提现申请已审核通过，金额：¥" + amount + "。款项将在1-3个工作日内转入您的银行账户，请注意查收。");
        msg.setActionUrl("/merchant/financial");
        msg.setRelatedType("WITHDRAWAL");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送提现通过消息给商家: merchantId={}, amount={}", merchantId, amount);
    }

    @Override
    public void sendWithdrawalRejectedMessage(Integer merchantId, String amount, String reason) {
        Message msg = new Message();
        msg.setSenderType("SYSTEM");
        msg.setSenderName("系统");
        msg.setReceiverId(merchantId);
        msg.setReceiverType("MERCHANT");
        msg.setType(MessageType.ACCOUNT.getCode());
        msg.setTitle("提现申请被拒绝");
        msg.setContent("您的提现申请（金额：¥" + amount + "）已被拒绝。原因：" + reason + "。如有疑问请联系平台客服。");
        msg.setActionUrl("/merchant/financial");
        msg.setRelatedType("WITHDRAWAL");
        msg.setIsRead(0);
        msg.setPriority(1);
        msg.setSendType("SITE");
        messageMapper.insert(msg);
        log.info("已发送提现拒绝消息给商家: merchantId={}, amount={}, reason={}", merchantId, amount, reason);
    }

    @Override
    public void sendActivityToAll(String title, String content, String actionUrl) {
        List<User> allUsers = userMapper.selectAll(new User());
        List<Message> messages = new ArrayList<>();

        for (User user : allUsers) {
            if ("ADMIN".equals(user.getRole()))
                continue;
            String receiverType = "MERCHANT".equals(user.getRole()) ? "MERCHANT" : "USER";

            Message msg = new Message();
            msg.setSenderType("ADMIN");
            msg.setSenderName("平台");
            msg.setReceiverId(user.getId());
            msg.setReceiverType(receiverType);
            msg.setType(MessageType.ACTIVITY.getCode());
            msg.setTitle(title);
            msg.setContent(content);
            msg.setActionUrl(actionUrl);
            msg.setIsRead(0);
            msg.setPriority(1);
            msg.setSendType("SITE");
            messages.add(msg);
        }

        if (!messages.isEmpty()) {
            messageMapper.insertBatch(messages);
        }
        log.info("已发送平台活动消息给所有用户: title={}, count={}", title, messages.size());
    }

    @Override
    public void sendMerchantMessage(Integer merchantId, String title, String content, String actionUrl) {
        List<User> allUsers = userMapper.selectAll(new User());
        List<Message> messages = new ArrayList<>();

        for (User user : allUsers) {
            if (!"USER".equals(user.getRole()))
                continue;

            Message msg = new Message();
            msg.setSenderType("MERCHANT");
            msg.setSenderName("商家");
            msg.setSenderId(merchantId);
            msg.setReceiverId(user.getId());
            msg.setReceiverType("USER");
            msg.setType(MessageType.ACTIVITY.getCode());
            msg.setTitle(title);
            msg.setContent(content);
            msg.setActionUrl(actionUrl);
            msg.setRelatedId(merchantId);
            msg.setRelatedType("MERCHANT");
            msg.setIsRead(0);
            msg.setPriority(0);
            msg.setSendType("SITE");
            messages.add(msg);
        }

        if (!messages.isEmpty()) {
            messageMapper.insertBatch(messages);
        }
        log.info("已发送商家消息给所有用户: merchantId={}, title={}, count={}", merchantId, title, messages.size());
    }

    @Override
    public void sendActivityToUsers(String title, String content, String actionUrl, String targetGroup) {
        List<User> allUsers = userMapper.selectAll(new User());
        List<Message> messages = new ArrayList<>();

        for (User user : allUsers) {
            if ("ADMIN".equals(user.getRole()))
                continue;

            boolean shouldSend = false;
            if ("ALL".equals(targetGroup)) {
                shouldSend = true;
            } else if ("USER".equals(targetGroup) && "USER".equals(user.getRole())) {
                shouldSend = true;
            } else if ("MERCHANT".equals(targetGroup) && "MERCHANT".equals(user.getRole())) {
                shouldSend = true;
            } else if ("VIP".equals(targetGroup) && "USER".equals(user.getRole()) && user.getIsVip() != null
                    && user.getIsVip() == 1) {
                shouldSend = true;
            }

            if (shouldSend) {
                String receiverType = "MERCHANT".equals(user.getRole()) ? "MERCHANT" : "USER";

                Message msg = new Message();
                msg.setSenderType("ADMIN");
                msg.setSenderName("平台");
                msg.setReceiverId(user.getId());
                msg.setReceiverType(receiverType);
                msg.setType(MessageType.ACTIVITY.getCode());
                msg.setTitle(title);
                msg.setContent(content);
                msg.setActionUrl(actionUrl);
                msg.setIsRead(0);
                msg.setPriority(1);
                msg.setSendType("SITE");
                messages.add(msg);
            }
        }

        if (!messages.isEmpty()) {
            messageMapper.insertBatch(messages);
        }
        log.info("已发送平台活动消息: title={}, targetGroup={}, count={}", title, targetGroup, messages.size());
    }

    @Override
    public void sendMerchantMessageToFollowers(Integer merchantId, String title, String content, String actionUrl) {
        sendMerchantMessage(merchantId, title, content, actionUrl);
        log.info("商家推送消息给关注者功能暂未实现，已发送给所有用户: merchantId={}", merchantId);
    }
}
