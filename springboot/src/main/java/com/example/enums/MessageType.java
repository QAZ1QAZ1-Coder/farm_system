package com.example.enums;

public enum MessageType {

    ORDER("ORDER", "订单通知"),
    DELIVERY("DELIVERY", "发货通知"),
    ACTIVITY("ACTIVITY", "平台活动"),
    SYSTEM("SYSTEM", "系统通知"),
    NOTICE("NOTICE", "平台公告"),
    ACCOUNT("ACCOUNT", "账户通知"),

    AUDIT("AUDIT", "审核通知"),
    INVENTORY("INVENTORY", "库存预警"),
    SHOP("SHOP", "店铺动态"),

    MERCHANT_AUDIT("MERCHANT_AUDIT", "商家审核"),
    GOODS_AUDIT("GOODS_AUDIT", "商品审核"),
    APPEAL("APPEAL", "解封申诉"),
    REPORT("REPORT", "举报处理"),
    MONITOR("MONITOR", "系统监控");

    private final String code;
    private final String description;

    MessageType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }

    public static MessageType fromCode(String code) {
        if (code == null) return null;
        for (MessageType type : values()) {
            if (type.code.equals(code)) return type;
        }
        return null;
    }

    public static boolean isUserType(String code) {
        return "ORDER".equals(code) || "DELIVERY".equals(code) || "ACTIVITY".equals(code) ||
               "SYSTEM".equals(code) || "NOTICE".equals(code) || "ACCOUNT".equals(code);
    }

    public static boolean isMerchantType(String code) {
        return "ORDER".equals(code) || "AUDIT".equals(code) || "DELIVERY".equals(code) ||
               "INVENTORY".equals(code) || "SHOP".equals(code) || "SYSTEM".equals(code) ||
               "NOTICE".equals(code) || "ACCOUNT".equals(code);
    }

    public static boolean isAdminType(String code) {
        return "MERCHANT_AUDIT".equals(code) || "GOODS_AUDIT".equals(code) ||
               "APPEAL".equals(code) || "REPORT".equals(code) || "MONITOR".equals(code) ||
               "SYSTEM".equals(code);
    }
}
