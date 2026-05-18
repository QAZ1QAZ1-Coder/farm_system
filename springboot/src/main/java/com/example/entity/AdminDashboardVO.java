package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class AdminDashboardVO {
    private BigDecimal totalSales;
    private Double salesGrowthRate;
    private BigDecimal platformCommission;
    private BigDecimal vipIncome;
    private Integer vipPaidCount;
    private BigDecimal totalProfit;
    private BigDecimal cancelledRefunded;
    private Integer newOrders;
    private Double orderGrowthRate;
    private Integer activeUsers;
    private Double userGrowthRate;
    private Integer merchantCount;
    private Integer pendingMerchants;
    private Integer approvedMerchants;
    private Integer productCount;
    private Integer pendingProducts;
    private Integer approvedProducts;
    private BigDecimal avgOrderValue;
    private String completionRate;
    private Integer todayOrders;
    private BigDecimal todaySales;
    private Integer refundCount;
    private List<MonthlySalesItem> salesTrend;
    private List<InventoryHealthItem> inventoryHealth;
    private List<RecentOrderItem> recentOrders;
    private List<DailySalesItem> dailySalesTrend;
    private List<TopProductItem> topProducts;
    private Map<String, Object> orderStatusStats;

    @Data
    public static class MonthlySalesItem {
        private String label;
        private BigDecimal value;
    }

    @Data
    public static class DailySalesItem {
        private String label;
        private BigDecimal value;
    }

    @Data
    public static class TopProductItem {
        private String name;
        private Integer salesCount;
        private BigDecimal salesAmount;
    }

    @Data
    public static class InventoryHealthItem {
        private String name;
        private Integer percent;
        private String status;
    }

    @Data
    public static class RecentOrderItem {
        private Integer id;
        private String orderNo;
        private String supplier;
        private String product;
        private String status;
        private BigDecimal revenue;
        private String time;
    }
}
