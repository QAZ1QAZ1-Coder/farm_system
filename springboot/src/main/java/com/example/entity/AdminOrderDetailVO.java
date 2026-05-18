package com.example.entity;

import lombok.Data;
import java.util.List;
import java.time.LocalDateTime;

@Data
public class AdminOrderDetailVO {
    private Orders order;
    private List<OrderItem> orderItems;
    private Address address;
    private User buyer;
    private Merchant merchant;
    private List<AdminOrderNote> notes;
    private List<StatusTimeline> statusTimeline;

    @Data
    public static class StatusTimeline {
        private String status;
        private String statusName;
        private LocalDateTime time;
        private String description;
    }
}
