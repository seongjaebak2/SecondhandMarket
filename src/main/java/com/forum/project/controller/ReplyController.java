package com.forum.project.controller;

import com.forum.project.entity.ReplyEntity;
import com.forum.project.service.ReplyService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReplyController {

    private final ReplyService replyService;

    public ReplyController(ReplyService replyService) {
        this.replyService = replyService;
    }

    @PostMapping("/reply/register")
    public String registerReply(
            @RequestParam Long articleId,
            @RequestParam String content,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        // 1. 로그인 여부 확인
        if (authentication == null || authentication.getName() == null) {
            // 미로그인 시 로그인 페이지로 리다이렉트 (Security가 처리하지만 명시적으로 처리)
            return "redirect:/login";
        }

        if (content==null||content.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage","댓글 내용은 필수 입력 항목입니다.");
            return "redirect:/board/detail?articleId=" + articleId;
        }

        ReplyEntity replyEntity = new ReplyEntity();
        replyEntity.setArticleId(articleId);
        replyEntity.setContent(content);
        // Spring Security에서 현재 로그인된 사용자 ID를 가져옴
        replyEntity.setMemberId(authentication.getName());

        replyService.registerReply(replyEntity);

        // 댓글 등록 후 게시글 상세 페이지로 돌아감
        return "redirect:/board/detail?articleId=" + articleId;
    }

    /**
     * 댓글 삭제 처리 (작성자 본인만 가능)
     */
    @PostMapping("/reply/delete")
    public String deleteReply(
            @RequestParam Long replyId,
            @RequestParam Long articleId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        // 1. 로그인 여부 및 사용자 ID 확인
        if (authentication == null || authentication.getName() == null) {
            return "redirect:/login";
        }

        String memberId = authentication.getName();

        boolean deleted = replyService.deleteReply(replyId, memberId);
        if (!deleted) {
            redirectAttributes.addFlashAttribute("errorMessage","댓글 삭제 권한이 없거나 이미 삭제된 댓글입니다.");
        }


        return "redirect:/board/detail?articleId=" + articleId;
    }
}
