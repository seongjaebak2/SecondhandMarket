package com.forum.project.service;

import com.forum.project.entity.ReplyEntity;
import java.util.List;

public interface ReplyService {

    void registerReply(ReplyEntity replyEntity);

    List<ReplyEntity> getRepliesByArticleId(Long articleId);

    ReplyEntity getReplyById(Long replyId);

    boolean updateReply(ReplyEntity replyEntity, String memberId);

    boolean deleteReply(Long replyId, String memberId);
}
