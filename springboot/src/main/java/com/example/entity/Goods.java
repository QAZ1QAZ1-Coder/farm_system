package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Goods {
    private Integer id;
    private String name;
    private String img;
    private String descr;
    private String channel;
    private String specials;
    private BigDecimal price;
    private String unit;
    private Integer store;
    private Integer categoryId;
    private String categoryName;
    private Integer sold;

}
