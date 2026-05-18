package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Cart {
    private Integer id;
    private Integer userId;
    private Integer goodsId;
    private Integer addressId;
    private Integer num;
    private BigDecimal price;
    private BigDecimal total;
    private Boolean selected;
    private String createTime;
    private String updateTime;

    private String goodsName;
    private String goodsImg;
    private String goodsDescr;
    private String goodsSpecials;
    private String goodsUnit;
    private Integer goodsStore;
    private Integer goodsSold;
    private BigDecimal goodsShipFee; // 商品运费
    private Integer categoryId;
    private String categoryName;
    private String goodsStatus; // 商品状态：ON_SALE（在售）、OFF_SALE（已下架）
    private Integer merchantId; // 商家ID
    private String shopName; // 店铺名称（品牌名）
    private String shopLogo; // 商家Logo

    private String consignee;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String addressDetail;

    public String getFullAddress() {
        if (province == null && city == null && district == null && addressDetail == null) {
            return "";
        }
        return (province != null ? province : "") +
                (city != null ? city : "") +
                (district != null ? district : "") +
                (addressDetail != null ? addressDetail : "");
    }
}
