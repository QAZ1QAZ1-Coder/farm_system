package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class MessageVO {
    private Integer id;
    private String title;
    private String content;
    private String type;
    private String typeDesc;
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
}
