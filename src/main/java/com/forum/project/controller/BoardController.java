package com.forum.project.controller;

import com.forum.project.dto.ArticleListResponse;
import com.forum.project.dto.Pagination;
import com.forum.project.entity.ArticleEntity;
import com.forum.project.entity.FileEntity;
import com.forum.project.entity.ReplyEntity;
import com.forum.project.service.ArticleService;
import com.forum.project.service.ReplyService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;

@Controller
public class BoardController {

    private final ArticleService articleService;
    private final ReplyService replyService;

    public BoardController(ArticleService articleService, ReplyService replyService) {
        this.articleService = articleService;
        this.replyService = replyService;
    }

    @GetMapping({"/board/list"})
    public String articleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String searchKeyword,
            Model model) {

        Pagination pagination = articleService.getPagination(searchType, searchKeyword, page);

        List<ArticleListResponse> articles = articleService.getArticleList(
                searchType, searchKeyword, pagination.getOffset(), pagination.getPageSize()
        );

        model.addAttribute("articles", articles);
        model.addAttribute("pagination", pagination);


        model.addAttribute("searchType", searchType);
        model.addAttribute("searchKeyword", searchKeyword);
        return "board/list";
    }

    @GetMapping("/board/register")
    public String registerForm(Model model, Authentication authentication) {
        // 비로그인 사용자 접근 방지 (시큐리티 설정으로도 가능하지만, 여기서 한 번 더 체크)
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        model.addAttribute("articleEntity", new ArticleEntity());
        return "board/register";
    }

    // 외래 키 오류 방지 로직 포함
    @PostMapping("/board/register")
    public String registerArticle(@Valid @ModelAttribute ArticleEntity articleEntity,
                                  BindingResult bindingResult,
                                  @RequestParam("files") List<MultipartFile> files,
                                  Authentication authentication) {
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            return "board/register";
        }

        String memberId = authentication.getName();
        articleEntity.setMemberId(memberId); // 로그인된 ID 설정

        articleService.registerArticle(articleEntity, files);
        return "redirect:/board/list";
    }

    @GetMapping("/board/edit")
    public String editForm(@RequestParam Long articleId, Model model, Authentication authentication) {
        ArticleEntity article = articleService.getArticleById(articleId);

        if (authentication == null || !article.getMemberId().equals(authentication.getName())) {
            return "redirect:/board/detail?articleId=" + articleId;
        }
        model.addAttribute("articleEntity", article);

        // 기존 파일 목록을 가져와 모델에 추가
        List<FileEntity> files = articleService.getFilesByArticleId(articleId);
        model.addAttribute("files", files);

        return "board/edit";
    }

    @PostMapping("/board/edit")
    public String editArticle(@Valid @ModelAttribute ArticleEntity articleEntity,
                              BindingResult bindingResult,
                              // 삭제할 파일 ID 목록을 받습니다.
                              @RequestParam(value = "filesToDelete", required = false) List<Long> filesToDelete,
                              @RequestParam(value="newFiles",required=false) List<MultipartFile> newFiles,
                              Authentication authentication,
                              Model model) {

        if (bindingResult.hasErrors()) {
            // 에러 발생 시 기존 파일 목록을 다시 로드하여 폼에 표시
            List<FileEntity> files = articleService.getFilesByArticleId(articleEntity.getArticleId());
            model.addAttribute("files", files);
            return "board/edit";
        }

        ArticleEntity originalArticle = articleService.getArticleById(articleEntity.getArticleId());

        if (authentication == null || !originalArticle.getMemberId().equals(authentication.getName())) {
            return "redirect:/board/detail?articleId=" + articleEntity.getArticleId();
        }

        String memberId = authentication.getName();

        // ArticleService로 filesToDelete와 newFiles를 모두 전달하여 처리
        articleService.updateArticle(articleEntity, memberId, newFiles, filesToDelete);

        return "redirect:/board/detail?articleId=" + articleEntity.getArticleId();
    }

    @PostMapping("/board/delete")
    public String deleteArticle(@RequestParam Long articleId, Authentication authentication) {
        ArticleEntity article = articleService.getArticleById(articleId);

        if (article == null) {
            return "redirect:/board/list";
        }
        if (authentication == null || !article.getMemberId().equals(authentication.getName())) {
            return "redirect:/board/detail?articleId=" + articleId;
        }
        String memberId = authentication.getName();

        articleService.deleteArticle(articleId,  memberId);

        return "redirect:/board/list";
    }

    @GetMapping("/board/detail")
    public String articleView(@RequestParam Long articleId, Model model, HttpSession session) {

        String sessionKey = "viewed_" + articleId;

        if (session.getAttribute(sessionKey) == null) {
            articleService.incrementViewCount(articleId);
            session.setAttribute(sessionKey, true);
        }

        ArticleEntity article = articleService.getArticleById(articleId);
        if (article == null) {
            return "redirect:/board/list";
        }

        List<ReplyEntity> replies = replyService.getRepliesByArticleId(articleId);
        List<FileEntity> files = articleService.getFilesByArticleId(articleId);
        model.addAttribute("article", article);
        model.addAttribute("replies", replies); // 🚨 Model에 댓글 목록 추가
        model.addAttribute("files", files);

        return "board/detail";
    }

}