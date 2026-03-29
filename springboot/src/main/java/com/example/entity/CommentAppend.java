package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentAppend {
    private Integer id;
    private Integer commentId;
    private Integer userId;
    private String content;
    private String images;
    private LocalDateTime createTime;

    private String userName;
    private String userAvatar;
}
