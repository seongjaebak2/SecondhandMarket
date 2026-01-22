package com.forum.project.service;

import com.forum.project.entity.FileEntity;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    void uploadFiles(Long articleId, List<MultipartFile> files);

    List<FileEntity> getFilesByArticleId(Long articleId);

    FileEntity getFileById(Long fileId);

    void deleteFilesByArticleId(Long articleId);

    // **[추가]** 파일 ID 목록을 받아 파일을 삭제하는 메서드 (선택적 삭제)
    void deleteFilesByIds(List<Long> fileIds);

    Resource getFileResource(String storedFileName);
}