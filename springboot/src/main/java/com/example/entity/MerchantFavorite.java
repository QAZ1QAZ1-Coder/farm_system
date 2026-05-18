package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MerchantFavorite {
    private Integer id;
    private Integer userId;
    private Integer merchantId;
    private String shopName;
    private String logo;
    private LocalDateTime createTime;
}
