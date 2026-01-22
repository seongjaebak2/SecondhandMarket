package com.forum.project.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MemberEntity {
    @NotBlank(message = "아이디는 필수 입력 값입니다.")
    private String memberId;

    private String password;

    @NotBlank(message = "이메일은 필수 입력 값입니다.")
    private String email;

    @NotBlank(message = "이름은 필수 입력 값입니다.")
    private String name;

    @NotBlank(message = "우편번호는 필수 입력 항목입니다.")
    private String zipCode;

    @NotBlank(message = "기본 주소는 필수 입력 항목입니다.")
    private String mainAddress;

    @NotBlank(message = "상세 주소는 필수 입력 항목입니다.")
    private String detailAddress;

    private String role;
    private LocalDateTime regDate; // 회원: REG_DATE
}