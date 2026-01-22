package com.forum.project.mapper;

import com.forum.project.entity.FileEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FileMapper {
    void insertFile(FileEntity fileEntity);

    List<FileEntity> selectFilesByArticleId(Long articleId);

    void deleteFilesByArticleId(Long articleId);

    FileEntity selectFileById(Long fileId);

    /**
     * 파일 ID 목록을 받아 해당 FileEntity 목록을 조회합니다. (물리적 파일 삭제를 위해 사용)
     * @param fileIds 삭제할 파일 ID 목록
     * @return 조회된 파일 엔티티 목록
     */
    List<FileEntity> selectFilesByIds(@Param("fileIds") List<Long> fileIds);

    /**
     * 파일 ID 목록을 받아 DB에서 해당 레코드를 삭제합니다.
     * @param fileIds 삭제할 파일 ID 목록
     */
    void deleteFilesByIds(@Param("fileIds") List<Long> fileIds);
}