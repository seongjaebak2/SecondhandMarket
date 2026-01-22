package com.forum.project.service;

import com.forum.project.dto.ArticleListResponse;
import com.forum.project.dto.Pagination;
import com.forum.project.entity.ArticleEntity;
import com.forum.project.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ArticleService {

    List<ArticleListResponse> getArticleList(String searchType, String searchKeyword, int offset, int pageSize);

    List<ArticleEntity> getArticleListByMemberId(String memberId, int offset, int pageSize);

    int getTotalArticlesByMemberId(String memberId);

    ArticleEntity getArticleById(Long articleId);

    void registerArticle(ArticleEntity articleEntity,List<MultipartFile> files);

    // **[수정]** filesToDelete 인자를 추가하여 4개의 인자로 시그니처를 변경합니다.
    void updateArticle(ArticleEntity articleEntity, String memberId,
                       List<MultipartFile> newFiles, List<Long> filesToDelete);

    void incrementViewCount(Long articleId);

    void deleteArticle(Long articleId, String memberId);

    int getTotalArticles(String searchType, String searchKeyword);

    Pagination getPagination(String searchType, String searchKeyword, int currentPage);

    List<FileEntity> getFilesByArticleId(Long articleId);

    // getPaginationByMemberId는 ArticleServiceImpl에만 정의되어 있으므로 인터페이스에는 포함하지 않습니다.
}