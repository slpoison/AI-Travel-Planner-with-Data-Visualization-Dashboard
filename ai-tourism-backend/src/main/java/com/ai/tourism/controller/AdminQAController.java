package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/qa")
@CrossOrigin
public class AdminQAController {

    private final Map<Long, Map<String, Object>> questions = new HashMap<>();
    private final Map<Long, List<Map<String, Object>>> answers = new HashMap<>();
    private Long idCounter = 7L;

    public AdminQAController() {
        initDemoData();
    }

    private void initDemoData() {
        Map<String, Object> q1 = new HashMap<>();
        q1.put("id", 1L);
        q1.put("title", "去重庆需要准备什么？");
        q1.put("content", "重庆是山城，建议穿舒适的运动鞋。夏季炎热潮湿，冬季阴冷...");
        q1.put("authorName", "旅行新手");
        q1.put("authorId", 1);
        q1.put("status", "SOLVED");
        q1.put("tags", Arrays.asList("旅行攻略", "重庆"));
        q1.put("viewCount", 2341);
        q1.put("likeCount", 156);
        q1.put("answerCount", 2);
        q1.put("createdAt", "2024-03-10T10:00:00");
        questions.put(1L, q1);

        Map<String, Object> q2 = new HashMap<>();
        q2.put("id", 2L);
        q2.put("title", "国内旅游需要提前多久预订酒店？");
        q2.put("content", "旺季建议提前1-2周预订，热门景点周边建议提前1个月...");
        q2.put("authorName", "出游达人");
        q2.put("authorId", 2);
        q2.put("status", "ANSWERED");
        q2.put("tags", Arrays.asList("住宿建议"));
        q2.put("viewCount", 1892);
        q2.put("likeCount", 98);
        q2.put("answerCount", 1);
        q2.put("createdAt", "2024-02-28T14:00:00");
        questions.put(2L, q2);

        Map<String, Object> q3 = new HashMap<>();
        q3.put("id", 3L);
        q3.put("title", "旅行时如何保护个人财物安全？");
        q3.put("content", "建议使用防盗背包，重要物品随身携带，避免携带大量现金...");
        q3.put("authorName", "安全专家");
        q3.put("authorId", 3);
        q3.put("status", "ANSWERED");
        q3.put("tags", Arrays.asList("安全提示"));
        q3.put("viewCount", 1567);
        q3.put("likeCount", 124);
        q3.put("answerCount", 1);
        q3.put("createdAt", "2024-04-05T09:30:00");
        questions.put(3L, q3);

        Map<String, Object> q4 = new HashMap<>();
        q4.put("id", 4L);
        q4.put("title", "带老人旅行需要注意什么？");
        q4.put("content", "选择轻松的行程，避免长时间步行，准备常用药品...");
        q4.put("authorName", "孝顺子女");
        q4.put("authorId", 4);
        q4.put("status", "PENDING");
        q4.put("tags", Arrays.asList("旅行攻略", "注意事项"));
        q4.put("viewCount", 1234);
        q4.put("likeCount", 89);
        q4.put("answerCount", 0);
        q4.put("createdAt", "2024-05-01T10:00:00");
        questions.put(4L, q4);

        Map<String, Object> q5 = new HashMap<>();
        q5.put("id", 5L);
        q5.put("title", "如何选择合适的旅行保险？");
        q5.put("content", "根据行程选择，包含医疗、意外、行李丢失等保障...");
        q5.put("authorName", "保险顾问");
        q5.put("authorId", 5);
        q5.put("status", "ANSWERED");
        q5.put("tags", Arrays.asList("安全提示", "保险"));
        q5.put("viewCount", 987);
        q5.put("likeCount", 67);
        q5.put("answerCount", 1);
        q5.put("createdAt", "2024-03-20T16:00:00");
        questions.put(5L, q5);

        Map<String, Object> q6 = new HashMap<>();
        q6.put("id", 6L);
        q6.put("title", "测试问题");
        q6.put("content", "这是一个测试问题内容");
        q6.put("authorName", "当前用户");
        q6.put("authorId", 1);
        q6.put("status", "PENDING");
        q6.put("tags", Arrays.asList("测试"));
        q6.put("viewCount", 0);
        q6.put("likeCount", 0);
        q6.put("answerCount", 0);
        q6.put("createdAt", new Date().toString());
        questions.put(6L, q6);
    }

    @GetMapping
    public Result<Map<String, Object>> getAllQuestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {

        List<Map<String, Object>> allQuestions = new ArrayList<>(questions.values());

        if (status != null && !status.isEmpty()) {
            allQuestions.removeIf(q -> !status.equals(q.get("status")));
        }

        if (keyword != null && !keyword.isEmpty()) {
            allQuestions.removeIf(q -> !((String) q.get("title")).contains(keyword));
        }

        allQuestions.sort((a, b) -> ((String) b.get("createdAt")).compareTo((String) a.get("createdAt")));

        int total = allQuestions.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);

        List<Map<String, Object>> records = start < total ?
                allQuestions.subList(start, end) : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("size", size);
        result.put("current", page);

        return Result.success(result);
    }

    @PostMapping
    public Result<Map<String, Object>> createQuestion(@RequestBody Map<String, Object> questionData) {
        Long id = idCounter++;
        questionData.put("id", id);
        questionData.put("status", questionData.getOrDefault("status", "PENDING"));
        questionData.put("viewCount", 0);
        questionData.put("likeCount", 0);
        questionData.put("answerCount", 0);
        questionData.put("createdAt", new Date().toString());
        questionData.put("authorId", 1);
        questionData.put("authorName", "管理员");

        if (questionData.get("tags") == null) {
            questionData.put("tags", new ArrayList<>());
        }

        questions.put(id, questionData);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("message", "问答添加成功");

        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<Map<String, Object>> updateQuestion(@PathVariable Long id, @RequestBody Map<String, Object> questionData) {
        if (!questions.containsKey(id)) {
            return Result.error("问题不存在");
        }

        Map<String, Object> question = questions.get(id);
        if (questionData.containsKey("title")) {
            question.put("title", questionData.get("title"));
        }
        if (questionData.containsKey("content")) {
            question.put("content", questionData.get("content"));
        }
        if (questionData.containsKey("status")) {
            question.put("status", questionData.get("status"));
        }
        if (questionData.containsKey("tags")) {
            question.put("tags", questionData.get("tags"));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("message", "问答更新成功");

        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteQuestion(@PathVariable Long id) {
        if (!questions.containsKey(id)) {
            return Result.error("问题不存在");
        }

        questions.remove(id);
        answers.remove(id);

        return Result.success();
    }
}