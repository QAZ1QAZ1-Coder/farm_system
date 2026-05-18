package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Comment {
    private Integer id;
    private Integer userId;
    private Integer goodsId;
    private Integer orderId;
    private Integer merchantId;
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
    private Integer likeCount;
    private Integer commentCount;
    private Integer viewCount;
    private String merchantReply;
    private LocalDateTime merchantReplyTime;
    private String merchantReplyUser;

    private String userName;
    private String userAvatar;
    private String goodsName;
    private String goodsImg;
    private String orderNo;
    private BigDecimal price;
    private Integer num;
    private String date;

    private List<CommentAppend> appendList;
    private List<Comment> replyList;
    private Boolean isLiked;
}
