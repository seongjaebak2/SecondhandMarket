package com.forum.project.controller;

import com.forum.project.entity.ReplyEntity;
import com.forum.project.service.ReplyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController // RESTful API 컨트롤러
@RequestMapping("/api/replies") // 댓글 관련 API는 여기로 집중
public class ReplyRestController {

    private final ReplyService replyService;

    public ReplyRestController(ReplyService replyService) {
        this.replyService = replyService;
    }

    // U: 댓글 수정 (PUT /api/replies/{replyId})
    @PutMapping("/{replyId}")
    public ResponseEntity<String> updateReply(@PathVariable Long replyId,
                                              @Valid @RequestBody ReplyEntity replyEntity, // @Valid로 유효성 검증
                                              BindingResult bindingResult,
                                              Authentication authentication) {

        // 1. 유효성 검증 (내용 @NotBlank)
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body("댓글 내용이 비어있습니다.");
        }

        // 2. 로그인 확인
        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        String memberId = authentication.getName();
        replyEntity.setReplyId(replyId); // PathVariable의 ID를 엔티티에 설정

        // 3. 서비스 호출 및 권한 확인
        boolean updated = replyService.updateReply(replyEntity, memberId);

        if (updated) {
            return ResponseEntity.ok("댓글 수정이 완료되었습니다.");
        } else {
            // 수정 실패 (댓글이 없거나, 권한이 없는 경우)
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("댓글을 수정할 권한이 없거나 댓글이 존재하지 않습니다.");
        }
    }
}