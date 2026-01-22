package com.forum.project.mapper;

import com.forum.project.entity.MemberEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper {
    void insertMember(MemberEntity memberEntity);
    MemberEntity selectMemberById(String memberId);
    int countMemberId(String memberId);
    int updateMember(MemberEntity memberEntity);
    int updatePassword(MemberEntity memberEntity);
}