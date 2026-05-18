package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Notice;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.exception.CustomException;
import com.example.mapper.MerchantMapper;
import com.example.mapper.NoticeMapper;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统公告业务处理
 **/
@Service
public class NoticeService {

    private static final Logger log = LoggerFactory.getLogger(NoticeService.class);

    @Resource
    private NoticeMapper noticeMapper;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    @Resource
    private UserMapper userMapper;

    @Resource
    private MerchantMapper merchantMapper;

    /**
     * 新增
     */
    public void add(Notice notice) {
        // 自动设置时间
        notice.setTime(DateUtil.now());
        noticeMapper.insert(notice);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Notice notice) {
        log.info("=== NoticeService.updateById 被调用 === noticeId={}, status={}", notice.getId(), notice.getStatus());
        noticeMapper.updateById(notice);
        if ("published".equals(notice.getStatus())) {
            try {
                messageEventPublisher.publish(MessageEventType.ANNOUNCEMENT_PUBLISHED, java.util.Map.of(
                        "title", notice.getTitle() != null ? notice.getTitle() : "",
                        "content", notice.getContent() != null ? notice.getContent() : "",
                        "noticeId", notice.getId()));
            } catch (Exception e) {
                log.warn("发送公告消息失败: {}", e.getMessage());
            }
        } else if ("PENDING_REVIEW".equals(notice.getStatus())) {
            log.info("检测到 PENDING_REVIEW 状态，准备发送审核消息...");
            try {
                String merchantName = "未知商家";
                if (notice.getMerchantId() != null) {
                    log.info("查询商家信息: merchantId={}", notice.getMerchantId());
                    com.example.entity.Merchant merchant = merchantMapper.findById(notice.getMerchantId());
                    if (merchant != null) {
                        merchantName = merchant.getShopName() != null ? merchant.getShopName() : merchant.getUsername();
                        log.info("找到商家: shopName={}, username={}", merchant.getShopName(), merchant.getUsername());
                    } else {
                        log.warn("未找到商家: merchantId={}", notice.getMerchantId());
                    }
                } else {
                    log.warn("公告没有关联商家ID");
                }
                log.info("准备发布 NOTICE_AUDIT 事件: noticeId={}, title={}, merchantName={}",
                        notice.getId(), notice.getTitle(), merchantName);
                messageEventPublisher.publish(MessageEventType.NOTICE_AUDIT, java.util.Map.of(
                        "noticeId", notice.getId(),
                        "title", notice.getTitle() != null ? notice.getTitle() : "",
                        "merchantName", merchantName,
                        "merchantId", notice.getMerchantId() != null ? notice.getMerchantId() : 0));
                log.info("✅ 公告审核消息已发送成功: noticeId={}, title={}, merchant={}", notice.getId(), notice.getTitle(),
                        merchantName);
            } catch (Exception e) {
                log.error("❌ 发送公告审核消息失败: {}", e.getMessage(), e);
            }
        } else {
            log.info("状态不是 PENDING_REVIEW，跳过消息发送: status={}", notice.getStatus());
        }
    }

    /**
     * 根据标题查询
     */
    public Notice selectById(Integer id) {
        return noticeMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Notice> selectAll(Notice notice) {
        return noticeMapper.selectAll(notice);
    }

    /**
     * 分页查询
     */
    public PageInfo<Notice> selectPage(Notice notice, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectAll(notice);
        return PageInfo.of(list);
    }

    /**
     * 增加浏览量
     */
    public void incrementViews(Integer id) {
        noticeMapper.incrementViews(id);
    }

}
