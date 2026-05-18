package com.example.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Message {
    private Integer id;
    private String title;
    private String content;
    private String type;
    private List<String> typeList;
    private Integer senderId;
    private String senderType;
    private String senderName;
    private Integer receiverId;
    private String receiverType;
    private Integer relatedId;
    private String relatedType;
    private String actionUrl;
    private Integer isRead;
    private Integer priority;
    private String sendType;
    private Date createTime;
    private Integer isDeleted;
}
