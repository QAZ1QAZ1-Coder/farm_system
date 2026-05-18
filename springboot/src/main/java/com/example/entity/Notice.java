package com.example.entity;


import lombok.Data;


@Data
public class Notice {
    private Integer id;
    private String title;
    private String content;
    private String time;
    private String image;
    private String status;
    private Integer views;
    private String publisherType;
    private Integer merchantId;
    private String rejectReason;
}
