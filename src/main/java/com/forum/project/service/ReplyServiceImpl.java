package com.forum.project.service;

import com.forum.project.entity.ReplyEntity;
import com.forum.project.mapper.ReplyMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReplyServiceImpl implements ReplyService {
    private final ReplyMapper replyMapper;

    public ReplyServiceImpl(ReplyMapper replyMapper) {
        this.replyMapper = replyMapper;
    }

    @Override
    public List<ReplyEntity> getRepliesByArticleId(Long articleId) {
        return replyMapper.selectRepliesByArticleId(articleId);
    }

    @Override
    @Transactional
    public void registerReply(ReplyEntity replyEntity) {
        replyMapper.insertReply(replyEntity);
    }

    @Override
    @Transactional
    public boolean deleteReply(Long replyId, String memberId) {
        int deletedRows = replyMapper.deleteReply(replyId, memberId);
        return deletedRows > 0;
    }

    @Override
    public ReplyEntity getReplyById(Long replyId) {
        return replyMapper.selectReplyById(replyId);
    }

    @Override
    @Transactional
    public boolean updateReply(ReplyEntity replyEntity, String memberId) {
        replyEntity.setMemberId(memberId);
        int updatedRows = replyMapper.updateReply(replyEntity);
        return updatedRows > 0;
    }
}
