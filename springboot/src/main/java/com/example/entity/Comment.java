package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Comment {
    private Integer id;
    private Integer userId;
    private Integer goodsId;
    private Integer orderId;
    private Integer parentId;
    private String content;
    private Integer rating;
    private String images;
    private Boolean isAnonymous;
    private String status;
    private String adminReply;
    private LocalDateTime adminReplyTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private String userName;
    private String userAvatar;
    private String goodsName;
    private String goodsImg;
    private String orderNo;

    private List<CommentAppend> appendList;
    private List<Comment> replyList;
}
