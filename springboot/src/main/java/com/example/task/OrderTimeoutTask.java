package com.example.task;

import com.example.service.OrdersService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderTimeoutTask {

    @Resource
    private OrdersService ordersService;

    @Scheduled(fixedRate = 60000)
    public void processExpiredOrders() {
        ordersService.processExpiredOrders();
    }
}
