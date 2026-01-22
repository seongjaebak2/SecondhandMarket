package com.forum.project.service;

import com.forum.project.entity.FileEntity;
import com.forum.project.mapper.FileMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;


@Service
public class FileServiceImpl implements FileService {
    private final String uploadDir;
    private final FileMapper fileMapper;

    public FileServiceImpl(@Value("${file.upload.dir}") String uploadDir, FileMapper fileMapper) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().toString();
        this.fileMapper = fileMapper;


        try {
            Files.createDirectories(Paths.get(this.uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }

    @Override
    @Transactional
    public void uploadFiles(Long articleId, List<MultipartFile> files) {
        for (MultipartFile file : files) {
            if (file.isEmpty() || file.getSize() == 0) {
                continue;
            }

            String originalFileName = file.getOriginalFilename();

            String storedFileName = UUID.randomUUID().toString() + "_" + originalFileName;

            Path targetLocation = Paths.get(this.uploadDir).resolve(storedFileName);

            try {
                file.transferTo(targetLocation.toFile());

                FileEntity fileEntity = new FileEntity();
                fileEntity.setArticleId(articleId);
                fileEntity.setOriginalFileName(originalFileName);
                fileEntity.setStoredFileName(storedFileName);
                fileEntity.setFileSize(file.getSize());

                fileMapper.insertFile(fileEntity);
            } catch (IOException e) {
                throw new RuntimeException("Could not store file" + originalFileName, e);
            }
        }
    }

    @Override
    public List<FileEntity> getFilesByArticleId(Long articleId) {
        return fileMapper.selectFilesByArticleId(articleId);
    }

    @Override
    public FileEntity getFileById(Long fileId) {
        return fileMapper.selectFileById(fileId);
    }

    // **[수정]** 파일 ID 목록을 받아 파일을 삭제하는 로직 (Null 체크 강화)
    @Override
    @Transactional
    public void deleteFilesByIds(List<Long> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }

        // 1. 파일 ID 목록으로 FileEntity 목록 조회 (물리적 파일 삭제를 위해)
        List<FileEntity> filesToDelete = fileMapper.selectFilesByIds(fileIds);

        for (FileEntity file : filesToDelete) {

            // **NullPointerException 방지: FileEntity 객체 자체에 대한 명시적인 Null 체크**
            if (file == null) {
                System.err.println("Skipping file deletion: Encountered a null FileEntity from database.");
                continue;
            }

            // 저장된 파일 이름이 null 또는 비어 있는지 확인
            String storedFileName = file.getStoredFileName();
            if (storedFileName == null || storedFileName.isEmpty()) {
                System.err.println("Skipping file deletion: Stored file name is invalid for FileEntity ID: " + file.getFileId());
                continue;
            }

            // 2. 물리적 파일 삭제
            Path filePath = Paths.get(this.uploadDir).resolve(storedFileName);
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // 파일 삭제 실패 시에도 DB 트랜잭션은 유지하기 위해 예외를 던지지 않습니다.
                System.err.println("Failed to delete physical file " + storedFileName + " Error: " + e.getMessage());
            }
        }
        // 3. DB 레코드 삭제
        fileMapper.deleteFilesByIds(fileIds);
    }

    @Override
    @Transactional
    public void deleteFilesByArticleId(Long articleId) {
        List<FileEntity> filesToDelete = fileMapper.selectFilesByArticleId(articleId);

        for (FileEntity file : filesToDelete) {
            // **NullPointerException 방지: FileEntity 객체 자체에 대한 명시적인 Null 체크**
            if (file == null) {
                System.err.println("Skipping file deletion: Encountered a null FileEntity from database.");
                continue;
            }

            // 저장된 파일 이름이 null 또는 비어 있는지 확인
            String storedFileName = file.getStoredFileName();
            if (storedFileName == null || storedFileName.isEmpty()) {
                // articleId가 null일 수 있으므로 ID 출력은 생략합니다.
                System.err.println("Skipping file deletion: Stored file name is invalid for article ID: " + articleId);
                continue;
            }

            Path filePath = Paths.get(this.uploadDir).resolve(storedFileName);
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                System.err.println("Failed to delete physical file " + storedFileName + " Error: " + e.getMessage());
            }
        }
        fileMapper.deleteFilesByArticleId(articleId);
    }

    @Override
    public Resource getFileResource(String storedFileName) {
        try {
            Path filePath = Paths.get(this.uploadDir).resolve(storedFileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file " + storedFileName);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("파일 리소스 로딩 오류 발생: " + storedFileName, e);
        }

    }
}