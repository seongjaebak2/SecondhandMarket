package com.forum.project.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleListResponse {
    private Long articleId;
    private String title;
    private String memberName;
    private int viewCount;
    private int replyCount;
    private LocalDateTime createDate;

    private Integer price;
    private String mainAddress;
    private Long firstFileId;
}
