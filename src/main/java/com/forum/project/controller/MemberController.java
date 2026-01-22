package com.forum.project.controller;

import com.forum.project.dto.Pagination;
import com.forum.project.entity.ArticleEntity;
import com.forum.project.entity.MemberEntity;
import com.forum.project.service.ArticleService;
import com.forum.project.service.ArticleServiceImpl;
import com.forum.project.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MemberController {

    private final MemberService memberService;
    private final ArticleService articleService;

    public MemberController(MemberService memberService, ArticleService articleService) {
        this.memberService = memberService;
        this.articleService = articleService;
    }

    @GetMapping("/join")
    public String joinForm(Model model) {
        if (!model.containsAttribute("memberEntity")) {
            model.addAttribute("memberEntity", new MemberEntity());
        }
        return "member/join";
    }

    @PostMapping("/join")
    public String registerMember(
            @ModelAttribute MemberEntity memberEntity,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        if (!memberEntity.getPassword().equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match");
            redirectAttributes.addFlashAttribute("memberEntity", memberEntity);
            return "redirect:/join";
        }

        if (memberService.isMemberIdExists(memberEntity.getMemberId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Member already exists");
            redirectAttributes.addFlashAttribute("memberEntity", memberEntity);
            return "redirect:/join";
        }

        memberService.registerMember(memberEntity);

        redirectAttributes.addFlashAttribute("successMessage", "회원가입이 완료되었습니다! 로그인해 주세요.");

        return "redirect:/login";
    }

    // Spring Security의 기본 로그인 처리 경로입니다.
    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    @GetMapping("/mypage")
    public String mypage(@RequestParam(defaultValue = "1") int page,
                         Model model,
                         Authentication authentication) {

        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String memberId = authentication.getName();

        MemberEntity member = memberService.getMemberById(memberId);
        member.setPassword(null);

        Pagination pagination = ((ArticleServiceImpl) articleService).getPaginationByMemberId(memberId, page);

        List<ArticleEntity> memberArticles = articleService.getArticleListByMemberId(
                memberId, pagination.getOffset(), pagination.getPageSize()
        );

        model.addAttribute("member", member);
        model.addAttribute("memberArticles", memberArticles);
        model.addAttribute("pagination", pagination);

        return "mypage/index";
    }

    @GetMapping("/mypage/edit")
    public String editForm(Model model, Authentication authentication) {
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String memberId = authentication.getName();
        MemberEntity member = memberService.getMemberById(memberId);

        member.setPassword("");

        model.addAttribute("memberEntity", member);

        return "mypage/edit";
    }


    @PostMapping("/mypage/edit")
    public String editMember(@Valid @ModelAttribute MemberEntity memberEntity,
                             BindingResult bindingResult,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            memberEntity.setPassword("");
            return "mypage/edit";
        }

        String memberId = authentication.getName();
        memberEntity.setMemberId(memberId);

        boolean updated = memberService.updateMember(memberEntity);

        if (updated) {
            redirectAttributes.addFlashAttribute("message", "회원 정보 수정이 완료되었습니다.");
            return "redirect:/mypage";
        } else {
            redirectAttributes.addFlashAttribute("message", "정보 수정에 실패하였습니다.");
            return "redirect:/mypage";
        }
    }

    @GetMapping("/mypage/password")
    public String passwordChangeForm(Authentication authentication) {
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        return "mypage/password_change";
    }

    @PostMapping("/mypage/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmNewPassword,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String memberId = authentication.getName();

        if(!newPassword.equals(confirmNewPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match");
            return "/mypage/password";
        }

        boolean success = memberService.changePassword(memberId, currentPassword, newPassword);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "비밀번호 변경 성공");
            return "redirect:/logout";
        }else {
            redirectAttributes.addFlashAttribute("errorMessage","현재 비밀번호가 일치하지 않거나 변경에 실패했습니다.");
            return "/mypage/password";
        }
    }
}