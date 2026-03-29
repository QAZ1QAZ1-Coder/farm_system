package com.example.entity;

import lombok.Data;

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
    private String status;
    private String time;
    private String goodsName;
    private String goodsImg;
    private String userName;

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

    private Double price;
    private Double total;
    private String specials;
    private String unit;

    private List<Orders> orderItemList;
    private List<Integer> cartIds;
    private Double totalPrice;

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
}