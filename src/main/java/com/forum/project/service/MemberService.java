package com.forum.project.service;

import com.forum.project.entity.MemberEntity;

public interface MemberService {
    void registerMember(MemberEntity memberEntity);
    MemberEntity getMemberById(String memberId);

    boolean isMemberIdExists(String memberId);

    boolean updateMember(MemberEntity memberEntity);

    boolean changePassword(String memberId, String currentPassword, String newPassword);

}