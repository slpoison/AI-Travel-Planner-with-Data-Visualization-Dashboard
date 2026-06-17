package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.UserFeedback;
import com.ai.tourism.service.FeedbackService;
import com.ai.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/feedback")
    public Result<UserFeedback> submitFeedback(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, String> request) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);

            String type = request.get("type");
            String content = request.get("content");

            if (type == null || content == null) {
                return Result.error("反馈类型和内容不能为空");
            }

            UserFeedback feedback = feedbackService.submitFeedback(userId, type, content);
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/feedback/my")
    public Result<List<UserFeedback>> getMyFeedbacks(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);

            List<UserFeedback> feedbacks = feedbackService.getUserFeedbacks(userId);
            return Result.success(feedbacks);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/admin/feedbacks")
    public Result<List<UserFeedback>> getAllFeedbacks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        try {
            List<UserFeedback> feedbacks = feedbackService.getAllFeedbacks(status, keyword);
            return Result.success(feedbacks);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/admin/feedbacks/{id}")
    public Result<UserFeedback> getFeedbackById(@PathVariable Long id) {
        try {
            UserFeedback feedback = feedbackService.getFeedbackById(id);
            if (feedback == null) {
                return Result.error("工单不存在");
            }
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/admin/feedbacks")
    public Result<UserFeedback> createFeedback(@RequestBody Map<String, String> request) {
        try {
            String userIdStr = request.get("userId");
            String type = request.get("type");
            String content = request.get("content");
            String status = request.get("status");

            if (userIdStr == null || type == null || content == null) {
                return Result.error("用户ID、类型和内容不能为空");
            }

            Long userId = Long.parseLong(userIdStr);
            UserFeedback feedback = feedbackService.createFeedback(userId, type, content, status);
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/admin/feedbacks/{id}")
    public Result<?> updateFeedback(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            String status = request.get("status");
            String reply = request.get("reply");

            boolean success = feedbackService.updateFeedback(id, content, status, reply);
            if (success) {
                return Result.success("更新成功");
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/admin/feedbacks/{id}/reply")
    public Result<?> replyFeedback(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String reply = request.get("reply");
            if (reply == null || reply.isEmpty()) {
                return Result.error("回复内容不能为空");
            }

            boolean success = feedbackService.replyFeedback(id, reply);
            if (success) {
                return Result.success("回复成功");
            } else {
                return Result.error("回复失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/feedbacks/{id}")
    public Result<?> deleteFeedback(@PathVariable Long id) {
        try {
            boolean success = feedbackService.deleteFeedback(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}