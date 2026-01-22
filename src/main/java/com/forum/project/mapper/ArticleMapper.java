package com.forum.project.mapper;

import com.forum.project.dto.ArticleListResponse;
import com.forum.project.entity.ArticleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper {
    List<ArticleListResponse> selectArticleList(@Param("searchType") String searchType,
                                                @Param("searchKeyword") String searchKeyword,
                                                @Param("offset") int offset,
                                                @Param("pageSize") int pageSize);

    List<ArticleEntity> selectArticleListByMemberId(@Param("memberId") String memberId,
                                                    @Param("offset") int offset,
                                                    @Param("pageSize") int pageSize);
    int getTotalArticlesByMemberId(@Param("memberId") String memberId);

    ArticleEntity selectArticleById(Long articleId);

    void insertArticle(ArticleEntity articleEntity);

    void updateArticle(ArticleEntity articleEntity);

    void incrementViewCount(Long articleId);

    void deleteArticle(Long articleId);


    int getTotalArticles(
            @Param("searchType") String searchType,
            @Param("searchKeyword") String searchKeyword
    );


}

