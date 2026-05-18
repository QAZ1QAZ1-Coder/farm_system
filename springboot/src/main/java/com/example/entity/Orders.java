package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Orders {
    private Integer id;
    private Integer orderId;
    private String orderNo;
    private Integer goodsId;
    private Integer num;
    private Integer userId;
    private Integer merchantId;
    private String status;
    private LocalDateTime time;
    private String goodsName;
    private String goodsImg;
    private String userName;
    private String userUsername;

    private Integer addressId;

    private String consignee;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String addressDetail;

    public String getFullAddress() {
        return province + city + district + addressDetail;
    }

    private String addressInfo;

    private BigDecimal price;
    private BigDecimal total;
    private String specials;
    private String unit;

    private List<Orders> orderItemList;
    private List<Integer> cartIds;
    private BigDecimal totalPrice;

    private String paymentMethod;
    private LocalDateTime payTime;
    private LocalDateTime expireTime;

    private String refundReason;
    private String refundType;
    private LocalDateTime refundTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime completeTime;
    private String refundStatus;
    private String refundRejectReason;
    private String rejectReason;
    private String rejectRemark;
    private BigDecimal totalAmount;
    private BigDecimal shipFee;
    private BigDecimal discount;

    private BigDecimal platformFee;
    private BigDecimal sellerIncome;

    private String merchantName;
    private String merchantLogo;
    private String merchantAddress;

    private Integer userDeleted;

    private String userRemark;

    private String cancelType;
}
