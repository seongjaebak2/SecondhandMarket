package com.forum.project.service;

import com.forum.project.dto.ArticleListResponse;
import com.forum.project.dto.Pagination;
import com.forum.project.entity.ArticleEntity;
import com.forum.project.entity.FileEntity;
import com.forum.project.mapper.ArticleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final FileService fileService;

    public ArticleServiceImpl(ArticleMapper articleMapper, FileService fileService) {
        this.articleMapper = articleMapper;
        this.fileService = fileService;
    }

    @Override
    public ArticleEntity getArticleById(Long articleId) {
        return articleMapper.selectArticleById(articleId);
    }

    @Override
    public List<ArticleEntity> getArticleListByMemberId(String memberId, int offset, int pageSize) {
        return articleMapper.selectArticleListByMemberId(memberId, offset, pageSize);
    }

    @Override
    public int getTotalArticlesByMemberId(String memberId) {
        return articleMapper.getTotalArticlesByMemberId(memberId);
    }

    public Pagination getPaginationByMemberId(String memberId, int currentPage){
        int totoalRecordCount = getTotalArticlesByMemberId(memberId);
        return new Pagination(totoalRecordCount, currentPage);
    }


    @Override
    @Transactional
    public void registerArticle(ArticleEntity articleEntity, List<MultipartFile> files) {
        articleMapper.insertArticle(articleEntity);
        Long articleId = articleEntity.getArticleId();

        if (files != null && !files.isEmpty()) {
            fileService.uploadFiles(articleId, files);
        }
    }

    @Override
    @Transactional
    // **[수정]** filesToDelete 파라미터를 추가하여 기존 파일의 선택적 삭제를 지원합니다.
    public void updateArticle(ArticleEntity articleEntity, String memberId,
                              List<MultipartFile> newFiles, List<Long> filesToDelete) {

        ArticleEntity originalArticle = articleMapper.selectArticleById(articleEntity.getArticleId());

        if (originalArticle == null || !originalArticle.getMemberId().equals(memberId)) {
            throw new AccessDeniedException("게시글을 수정할 권한이 없습니다.");
        }

        // 1. 게시글 내용 업데이트
        articleEntity.setUpdateDate(LocalDateTime.now());
        articleMapper.updateArticle(articleEntity);

        // 2. 명시적으로 삭제 요청된 기존 파일만 삭제 처리 (기존 파일 유지 로직)
        if (filesToDelete != null && !filesToDelete.isEmpty()) {
            fileService.deleteFilesByIds(filesToDelete);
        }

        // 3. 새로 업로드된 파일만 추가 처리 (새 파일 등록 로직)
        if (newFiles != null && !newFiles.isEmpty() &&
                newFiles.stream().anyMatch(f -> !f.isEmpty())) {
            fileService.uploadFiles(articleEntity.getArticleId(), newFiles);
        }
    }

    @Override
    @Transactional
    public void incrementViewCount(Long articleId) {
        articleMapper.incrementViewCount(articleId);
    }

    @Override
    @Transactional
    public void deleteArticle(Long articleId, String memberId) {
        ArticleEntity originalArticle = articleMapper.selectArticleById(articleId);

        if (originalArticle == null || !originalArticle.getMemberId().equals(memberId)) {
            throw new AccessDeniedException("게시글을 삭제할 권한이 없습니다.");
        }

        fileService.deleteFilesByArticleId(articleId);

        articleMapper.deleteArticle(articleId);
    }

    @Override
    public List<ArticleListResponse> getArticleList(String searchType, String searchKeyword, int offset, int pageSize) {
        return articleMapper.selectArticleList(searchType, searchKeyword, offset, pageSize);
    }

    @Override
    public int getTotalArticles(String searchType, String searchKeyword) {
        return articleMapper.getTotalArticles(searchType, searchKeyword);
    }

    @Override
    public Pagination getPagination(String searchType, String searchKeyword, int currentPage) {
        int totalRecordCount = getTotalArticles(searchType, searchKeyword);

        return new Pagination(totalRecordCount, currentPage);
    }

    @Override
    public List<FileEntity> getFilesByArticleId(Long articleId) {
        return fileService.getFilesByArticleId(articleId);
    }
}