package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/qa")
@CrossOrigin
public class QAController {

    private final Map<Long, Map<String, Object>> questions = new HashMap<>();
    private final Map<Long, List<Map<String, Object>>> answers = new HashMap<>();
    private Long idCounter = 1L;
    private Long answerIdCounter = 1L;

    public QAController() {
        initDemoData();
    }

    private void initDemoData() {
        Map<String, Object> q1 = new HashMap<>();
        q1.put("id", idCounter++);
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
        questions.put((Long) q1.get("id"), q1);

        List<Map<String, Object>> answers1 = new ArrayList<>();
        Map<String, Object> a1 = new HashMap<>();
        a1.put("id", answerIdCounter++);
        a1.put("questionId", 1L);
        a1.put("content", "去重庆旅游需要准备：\n1. 舒适的平底鞋 - 重庆多山路\n2. 肠胃药 - 火锅很辣\n3. 雨具 - 重庆天气多变\n4. 充电宝 - 导航很耗电");
        a1.put("authorName", "重庆本地通");
        a1.put("authorId", 2);
        a1.put("likeCount", 328);
        a1.put("createdAt", "2024-03-10T12:30:00");
        a1.put("accepted", true);
        answers1.add(a1);

        Map<String, Object> a2 = new HashMap<>();
        a2.put("id", answerIdCounter++);
        a2.put("questionId", 1L);
        a2.put("content", "建议带好防晒用品，即使是山城夏天也很晒。另外重庆口味偏辣，不太能吃辣的朋友可以提前说明要微辣或不辣。");
        a2.put("authorName", "旅行达人小李");
        a2.put("authorId", 3);
        a2.put("likeCount", 156);
        a2.put("createdAt", "2024-03-11T09:15:00");
        a2.put("accepted", false);
        answers1.add(a2);
        answers.put(1L, answers1);

        Map<String, Object> q2 = new HashMap<>();
        q2.put("id", idCounter++);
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
        questions.put((Long) q2.get("id"), q2);

        List<Map<String, Object>> answers2 = new ArrayList<>();
        Map<String, Object> a3 = new HashMap<>();
        a3.put("id", answerIdCounter++);
        a3.put("questionId", 2L);
        a3.put("content", "淡季提前3-5天即可，旺季（如五一、十一、春节）建议提前1-2周甚至1个月预订。热门景点如西湖、故宫周边经常满房，更要提前。");
        a3.put("authorName", "酒店顾问");
        a3.put("authorId", 4);
        a3.put("likeCount", 89);
        a3.put("createdAt", "2024-02-28T16:45:00");
        a3.put("accepted", false);
        answers2.add(a3);
        answers.put(2L, answers2);

        Map<String, Object> q3 = new HashMap<>();
        q3.put("id", idCounter++);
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
        questions.put((Long) q3.get("id"), q3);

        List<Map<String, Object>> answers3 = new ArrayList<>();
        Map<String, Object> a4 = new HashMap<>();
        a4.put("id", answerIdCounter++);
        a4.put("questionId", 3L);
        a4.put("content", "1. 使用防盗背包\n2. 将现金和证件分开放\n3. 避免在人多地方露财\n4. 使用酒店保险箱\n5. 保持手机等贵重物品在视线范围内");
        a4.put("authorName", "安全专家");
        a4.put("authorId", 5);
        a4.put("likeCount", 234);
        a4.put("createdAt", "2024-04-05T11:45:00");
        a4.put("accepted", false);
        answers3.add(a4);
        answers.put(3L, answers3);

        Map<String, Object> q4 = new HashMap<>();
        q4.put("id", idCounter++);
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
        questions.put((Long) q4.get("id"), q4);
        answers.put(4L, new ArrayList<>());

        Map<String, Object> q5 = new HashMap<>();
        q5.put("id", idCounter++);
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
        questions.put((Long) q5.get("id"), q5);

        List<Map<String, Object>> answers5 = new ArrayList<>();
        Map<String, Object> a5 = new HashMap<>();
        a5.put("id", answerIdCounter++);
        a5.put("questionId", 5L);
        a5.put("content", "选择旅行保险要考虑：\n1. 目的地（申根国家必须购买申根保险）\n2. 活动类型（高风险运动需要额外保险）\n3. 保额是否足够\n4. 是否有医疗直付服务\n5. 紧急救援服务");
        a5.put("authorName", "保险顾问");
        a5.put("authorId", 6);
        a5.put("likeCount", 156);
        a5.put("createdAt", "2024-03-20T18:30:00");
        a5.put("accepted", false);
        answers5.add(a5);
        answers.put(5L, answers5);
    }

    @GetMapping("/questions")
    public Result<Map<String, Object>> getQuestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location) {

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

    @GetMapping("/questions/{id}")
    public Result<Map<String, Object>> getQuestionById(@PathVariable Long id) {
        Map<String, Object> question = questions.get(id);
        if (question == null) {
            return Result.error("问题不存在");
        }

        question.put("answers", answers.getOrDefault(id, new ArrayList<>()));
        return Result.success(question);
    }

    @PostMapping("/question")
    public Result<Map<String, Object>> createQuestion(@RequestBody Map<String, Object> questionData) {
        Long id = idCounter++;
        questionData.put("id", id);
        questionData.put("status", "PENDING");
        questionData.put("viewCount", 0);
        questionData.put("likeCount", 0);
        questionData.put("answerCount", 0);
        questionData.put("createdAt", new Date().toString());
        questionData.put("authorId", 1);
        questionData.put("authorName", "当前用户");

        if (questionData.get("tags") == null) {
            questionData.put("tags", new ArrayList<>());
        }

        questions.put(id, questionData);
        answers.put(id, new ArrayList<>());

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("message", "问题发布成功");

        return Result.success(result);
    }

    @PostMapping("/answer")
    public Result<Map<String, Object>> createAnswer(@RequestBody Map<String, Object> answerData) {
        Long questionId = ((Number) answerData.get("questionId")).longValue();

        if (!questions.containsKey(questionId)) {
            return Result.error("问题不存在");
        }

        Map<String, Object> question = questions.get(questionId);
        question.put("answerCount", ((Integer) question.get("answerCount")) + 1);

        if ("PENDING".equals(question.get("status"))) {
            question.put("status", "ANSWERED");
        }

        Long id = answerIdCounter++;
        answerData.put("id", id);
        answerData.put("createdAt", new Date().toString());
        answerData.put("authorId", 1);
        answerData.put("authorName", "当前用户");
        answerData.put("likeCount", 0);
        answerData.put("accepted", false);

        answers.computeIfAbsent(questionId, k -> new ArrayList<>()).add(answerData);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("message", "回答提交成功");

        return Result.success(result);
    }

    @PostMapping("/check-sensitive")
    public Result<Map<String, Object>> checkSensitive(@RequestBody Map<String, Object> data) {
        String content = (String) data.get("content");
        List<String> sensitiveWords = Arrays.asList("敏感词1", "敏感词2", "敏感词3");

        for (String word : sensitiveWords) {
            if (content.contains(word)) {
                Map<String, Object> result = new HashMap<>();
                result.put("hasSensitive", true);
                result.put("word", word);
                return Result.success(result);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("hasSensitive", false);
        return Result.success(result);
    }

    @PutMapping("/question/{id}")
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
        result.put("message", "问题更新成功");

        return Result.success(result);
    }

    @DeleteMapping("/question/{id}")
    public Result<?> deleteQuestion(@PathVariable Long id) {
        if (!questions.containsKey(id)) {
            return Result.error("问题不存在");
        }

        questions.remove(id);
        answers.remove(id);

        return Result.success();
    }

    // 管理员接口
    @GetMapping("/admin/qa")
    public Result<Map<String, Object>> getAllQuestionsAdmin(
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

    @PutMapping("/admin/qa/{id}")
    public Result<Map<String, Object>> updateQuestionAdmin(@PathVariable Long id, @RequestBody Map<String, Object> questionData) {
        return updateQuestion(id, questionData);
    }

    @DeleteMapping("/admin/qa/{id}")
    public Result<?> deleteQuestionAdmin(@PathVariable Long id) {
        return deleteQuestion(id);
    }
}