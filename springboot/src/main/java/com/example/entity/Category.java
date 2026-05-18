package com.example.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Category {
    private Integer id;
    private String name;
    private String icon;
    private String description;
    private String status;
    private Integer parentId;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private Integer productCount;
    private String parentName;
    private List<Category> children;
}
