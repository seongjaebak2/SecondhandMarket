package com.forum.project.service;

import com.forum.project.entity.MemberEntity;
import com.forum.project.mapper.MemberMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Member;

@Service
public class MemberServiceImpl implements MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder; // 비밀번호 암호화 의존성

    public MemberServiceImpl(MemberMapper memberMapper, PasswordEncoder passwordEncoder) {
        this.memberMapper = memberMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void registerMember(MemberEntity memberEntity) {
        // 비밀번호 암호화
        memberEntity.setPassword(passwordEncoder.encode(memberEntity.getPassword()));
        // 기본 권한 설정
        memberEntity.setRole("ROLE_USER");
        memberMapper.insertMember(memberEntity);
    }

    @Override
    @Transactional
    public boolean updateMember(MemberEntity memberEntity) {
        MemberEntity existingMember = memberMapper.selectMemberById(memberEntity.getMemberId());

        if(existingMember == null){
            return false;
        }

        memberEntity.setPassword(existingMember.getPassword());

        int updatedRows = memberMapper.updateMember(memberEntity);

        return updatedRows > 0;
    }

    @Override
    public MemberEntity getMemberById(String memberId) {
        return memberMapper.selectMemberById(memberId);
    }

    @Override
    public boolean isMemberIdExists(String memberId) {
        return memberMapper.countMemberId(memberId) > 0;
    }

    @Override
    public boolean changePassword(String memberId, String currentPassword, String newPassword) {
        MemberEntity member = memberMapper.selectMemberById(memberId);

        if(member == null){
            return false;
        }

        if(!passwordEncoder.matches(currentPassword, member.getPassword())){
            return false;
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);

        MemberEntity updateEntity = new MemberEntity();
        updateEntity.setMemberId(memberId);
        updateEntity.setPassword(encodedNewPassword);

        return memberMapper.updatePassword(updateEntity) > 0;
    }
}