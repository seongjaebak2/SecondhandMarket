package com.forum.project.mapper;

import com.forum.project.entity.ReplyEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReplyMapper {

    void insertReply(ReplyEntity replyEntity);

    List<ReplyEntity> selectRepliesByArticleId(Long articleId);

    ReplyEntity selectReplyById(Long replyId);

    int updateReply(ReplyEntity replyEntity);

    int deleteReply(@Param("replyId") Long replyId, @Param("memberId") String memberId);
}
