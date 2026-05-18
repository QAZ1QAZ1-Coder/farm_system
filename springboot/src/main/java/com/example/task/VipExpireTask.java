package com.example.task;

import com.example.service.VipOrderService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class VipExpireTask {

    private static final Logger log = LoggerFactory.getLogger(VipExpireTask.class);

    @Resource
    private VipOrderService vipOrderService;

    @Scheduled(fixedRate = 300000)
    public void processExpiredVip() {
        try {
            vipOrderService.checkAndExpireVip();
        } catch (Exception e) {
            log.error("会员到期检查异常: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRate = 60000)
    public void processExpiredVipOrders() {
        try {
            int count = vipOrderService.cancelExpiredVipOrders();
            if (count > 0) {
                log.info("已自动取消 {} 个超时未支付的VIP订单", count);
            }
        } catch (Exception e) {
            log.error("VIP订单超时检查异常: {}", e.getMessage(), e);
        }
    }
}
