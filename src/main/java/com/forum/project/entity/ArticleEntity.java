package com.forum.project.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleEntity {
    private Long articleId;

    @NotBlank(message = "제목은 필수 입력 항목입니다.")
    @Size(max = 255, message = "제목은 255자를 초과할 수 없습니다.")
    private String title;

    @NotBlank(message = "내용은 필수 입력 항목입니다.")
    private String content;

    @NotBlank(message = "우편번호는 필수 입력 항목입니다.")
    private String zipCode;

    @NotBlank(message = "주소는 필수 입력 항목입니다.")
    private String mainAddress;

    @NotBlank(message = "상세 주소는 필수 입력 항목입니다.")
    private String detailAddress;

    private Integer price;

    private String memberId;
    private String memberName;
    private int viewCount;
    private int replyCount;
    private LocalDateTime createDate; // 게시글: CREATE_DATE
    private LocalDateTime updateDate;
}