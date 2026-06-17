package com.ai.tourism.service;

import com.ai.tourism.entity.UserFeedback;
import com.ai.tourism.mapper.UserFeedbackMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private UserFeedbackMapper feedbackMapper;

    public UserFeedback submitFeedback(Long userId, String type, String content) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setType(type);
        feedback.setContent(content);
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return feedback;
    }

    public UserFeedback createFeedback(Long userId, String type, String content, String status) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setType(type);
        feedback.setContent(content);
        feedback.setStatus(status != null ? status : "PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return feedback;
    }

    public UserFeedback getFeedbackById(Long id) {
        return feedbackMapper.selectById(id);
    }

    public List<UserFeedback> getUserFeedbacks(Long userId) {
        return feedbackMapper.selectList(
            new QueryWrapper<UserFeedback>()
                .eq("user_id", userId)
                .orderByDesc("created_at")
        );
    }

    public List<UserFeedback> getAllFeedbacks(String status, String keyword) {
        QueryWrapper<UserFeedback> queryWrapper = new QueryWrapper<UserFeedback>();
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                .like("content", keyword)
                .or()
                .like("reply", keyword)
            );
        }
        return feedbackMapper.selectList(queryWrapper.orderByDesc("created_at"));
    }

    public boolean replyFeedback(Long id, String reply) {
        UserFeedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setReply(reply);
            feedback.setStatus("PROCESSED");
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackMapper.updateById(feedback) > 0;
        }
        return false;
    }

    public boolean updateFeedback(Long id, String content, String status, String reply) {
        UserFeedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            if (content != null) feedback.setContent(content);
            if (status != null) feedback.setStatus(status);
            if (reply != null) feedback.setReply(reply);
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackMapper.updateById(feedback) > 0;
        }
        return false;
    }

    public boolean updateFeedbackStatus(Long id, String status) {
        UserFeedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setStatus(status);
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackMapper.updateById(feedback) > 0;
        }
        return false;
    }

    public boolean deleteFeedback(Long id) {
        return feedbackMapper.deleteById(id) > 0;
    }
}