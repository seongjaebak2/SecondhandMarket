package com.forum.project.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileEntity {
    private Long fileId;
    private Long articleId;
    private String originalFileName;
    private String storedFileName;
    private Long fileSize;
    private LocalDateTime uploadDate;
}
