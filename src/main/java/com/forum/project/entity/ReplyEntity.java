package com.forum.project.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReplyEntity {
    private Long replyId;
    private Long articleId;

    @NotBlank(message = "댓글 내용은 필수 입력 항목입니다.")
    private String content;
    private String memberId;
    private String memberName;
    private LocalDateTime createDate;
}
