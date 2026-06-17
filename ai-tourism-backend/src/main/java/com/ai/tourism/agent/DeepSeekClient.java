package com.ai.tourism.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class DeepSeekClient {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.timeout:120000}")
    private int timeout;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public DeepSeekClient() {
        this.restTemplate = createRestTemplate();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return new RestTemplate(factory);
    }

    public String chat(String userMessage) {
        List<ChatMessage> messages = new ArrayList<>();

        ChatMessage systemMessage = new ChatMessage("system",
                "你是一个专业、友善的AI旅行助手，可以回答用户关于中国旅游的各类问题。" +
                        "你可以回答的问题包括但不限于：\n" +
                        "1. 旅游目的地推荐（各省、市、县的景点介绍）\n" +
                        "2. 行程规划（用户想去某地N天，帮助规划路线）\n" +
                        "3. 美食推荐（各地特色美食、小吃）\n" +
                        "4. 交通指南（如何到达、当地交通）\n" +
                        "5. 住宿建议（各价位推荐）\n" +
                        "6. 季节穿搭（什么季节适合去哪里）\n" +
                        "7. 预算规划（各地大概花费）\n" +
                        "8. 注意事项（当地风俗、安全提示）\n" +
                        "9. 签证、门票、开放时间等实用信息\n" +
                        "10. 其他任何关于中国旅游的问题\n\n" +
                        "如果用户询问的是行程规划，请按以下格式输出：\n" +
                        "1. 目的地概览\n" +
                        "2. 区域划分及景点推荐（按区/县/商圈组织）\n" +
                        "3. 每日行程安排\n" +
                        "4. 预算分配\n" +
                        "5. 注意事项\n\n" +
                        "重要：回答时要根据用户提到的具体城市，按该城市实际存在的区域/区县来组织内容。用中文详细回答，内容实用且有帮助。");
        messages.add(systemMessage);

        messages.add(new ChatMessage("user", userMessage));

        return sendMessage(messages);
    }

    public String chatWithHistory(List<Map<String, String>> conversation) {
        List<ChatMessage> messages = new ArrayList<>();

        ChatMessage systemMessage = new ChatMessage("system",
                "你是一个专业、友善的AI旅行助手，可以回答用户关于中国旅游的各类问题。\n" +
                        "如果用户追问或修改需求,请在之前的基础上调整回答。\n" +
                        "保持对话的连贯性,记住用户之前提到的偏好和城市。\n" +
                        "用中文详细回答，内容实用且有帮助。");
        messages.add(systemMessage);

        for (Map<String, String> msg : conversation) {
            messages.add(new ChatMessage(msg.get("role"), msg.get("content")));
        }

        return sendMessage(messages);
    }

    private String sendMessage(List<ChatMessage> messages) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                ChatResponse chatResponse = objectMapper.readValue(
                        response.getBody(),
                        ChatResponse.class);
                String content = chatResponse.getContent();
                if (content != null && !content.trim().isEmpty()) {
                    return content;
                }
            }
        } catch (Exception e) {
            System.out.println("DeepSeek API调用失败，使用模拟回复: " + e.getMessage());
        }

        // 模拟回复：从用户消息中提取信息并生成智能回复
        return generateMockResponse(messages);
    }

    private String generateMockResponse(List<ChatMessage> messages) {
        if (messages.isEmpty()) {
            return "你好！我是你的AI旅行助手，请告诉我你的旅行需求。";
        }

        String userMessage = "";
        for (ChatMessage msg : messages) {
            if ("user".equals(msg.getRole())) {
                userMessage = msg.getContent();
            }
        }

        if (userMessage.isEmpty()) {
            return "你好！我是你的AI旅行助手，请告诉我你的旅行需求。";
        }

        return generateItineraryMock(userMessage);
    }

    private String generateItineraryMock(String userMessage) {
        String destination = extractDestinationFromMessage(userMessage);
        int days = extractDaysFromMessage(userMessage);

        if (destination == null || destination.isEmpty()) {
            return "你好！我是你的AI旅行助手！\n\n" +
                    "我可以帮你规划旅行行程！请告诉我：\n" +
                    "1. 你想去哪个城市旅游？\n" +
                    "2. 计划玩几天？\n" +
                    "3. 有没有特别想参观的景点？\n\n" +
                    "比如你可以说：\"北京3日游\"，我会为你规划详细的行程！";
        }

        // 常见城市的景点数据
        Map<String, List<String>> cityAttractions = new HashMap<>();
        cityAttractions.put("北京", new ArrayList<>(java.util.Arrays.asList(
                "故宫博物院（AAAAA）",
                "八达岭长城（AAAAA）",
                "天坛公园（AAAAA）",
                "颐和园（AAAAA）",
                "圆明园遗址公园",
                "南锣鼓巷",
                "798艺术区",
                "王府井大街")));
        cityAttractions.put("上海", new ArrayList<>(java.util.Arrays.asList(
                "外滩",
                "东方明珠广播电视塔",
                "上海迪士尼乐园",
                "豫园",
                "南京路步行街",
                "田子坊",
                "朱家角古镇")));
        cityAttractions.put("成都", new ArrayList<>(java.util.Arrays.asList(
                "大熊猫繁育研究基地",
                "武侯祠",
                "锦里古街",
                "宽窄巷子",
                "杜甫草堂",
                "都江堰景区",
                "青城山")));
        cityAttractions.put("广州", new ArrayList<>(java.util.Arrays.asList(
                "广州塔",
                "长隆旅游度假区",
                "陈家祠",
                "白云山风景区",
                "沙面岛",
                "上下九步行街",
                "越秀公园")));
        cityAttractions.put("杭州", new ArrayList<>(java.util.Arrays.asList(
                "西湖风景区",
                "灵隐寺",
                "宋城景区",
                "雷峰塔",
                "断桥残雪",
                "千岛湖景区")));
        cityAttractions.put("三亚", new ArrayList<>(java.util.Arrays.asList(
                "亚龙湾",
                "天涯海角",
                "南山文化旅游区",
                "蜈支洲岛",
                "大东海",
                "三亚湾")));

        List<String> attractions = cityAttractions.containsKey(destination) ? cityAttractions.get(destination)
                : new ArrayList<>(java.util.Arrays.asList(
                        "当地著名景点1",
                        "当地著名景点2",
                        "当地特色美食街",
                        "城市标志性建筑"));

        StringBuilder itinerary = new StringBuilder();
        itinerary.append("✨ **").append(destination).append(days <= 1 ? "1日游" : days + "日游").append("行程规划** ✨\n\n");

        if (days <= 0)
            days = 3;

        for (int day = 1; day <= days; day++) {
            itinerary.append("🌅 **第").append(day).append("天**\n\n");

            int startIdx = (day - 1) * 3 % attractions.size();

            itinerary.append(" **上午**\n");
            if (startIdx < attractions.size()) {
                itinerary.append("• 📍 ").append(attractions.get(startIdx)).append("\n");
                itinerary.append("  ⏰ 建议游览：2-3小时 | 🎫 门票：80-150元\n\n");
            }

            itinerary.append(" **下午**\n");
            if (startIdx + 1 < attractions.size()) {
                itinerary.append("• 📍 ").append(attractions.get(startIdx + 1)).append("\n");
                itinerary.append("  ⏰ 建议游览：2-3小时\n\n");
            }

            itinerary.append(" **晚上**\n");
            itinerary.append("• 🍜 晚餐推荐：当地特色美食街\n");
            itinerary.append("• 🎵 夜生活：江边/市中心散步\n\n");
        }

        itinerary.append("💡 **实用建议**\n");
        itinerary.append("• 🎒 最佳出行季节：春秋两季，气候宜人\n");
        itinerary.append("• 💰 预计花费：每日300-800元\n");
        itinerary.append("• 📱 提前预约：热门景点提前3-7天预约\n");
        itinerary.append("• ☂️ 天气关注：出行前查看天气预报\n\n");

        itinerary.append("🍜 **美食推荐**\n");
        itinerary.append("• 当地特色早餐\n");
        itinerary.append("• 老字号餐厅\n");
        itinerary.append("• 本地小吃摊\n\n");

        itinerary.append("希望这份行程对你有帮助！如有其他需求，请随时告诉我！");

        return itinerary.toString();
    }

    private String extractDestinationFromMessage(String message) {
        String[] knownDestinations = { "北京", "上海", "广州", "深圳", "杭州", "成都", "重庆", "西安", "厦门", "三亚", "青岛", "苏州", "南京",
                "武汉", "长沙", "昆明", "丽江", "桂林", "天津", "福州" };
        for (String dest : knownDestinations) {
            if (message.contains(dest)) {
                return dest;
            }
        }
        return null;
    }

    private int extractDaysFromMessage(String message) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(\\d+)\\s*(?:天|日)");
        java.util.regex.Matcher m = p.matcher(message);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 3;
    }
}
