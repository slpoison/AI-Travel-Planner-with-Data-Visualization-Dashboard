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
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class MinimaxClient {

    @Value("${minimax.api-key}")
    private String apiKey;

    @Value("${minimax.group-id}")
    private String groupId;

    @Value("${minimax.api-url}")
    private String apiUrl;

    @Value("${minimax.model}")
    private String model;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MinimaxClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    public String chat(String userMessage) {
        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(new HashMap<String, String>() {
            {
                put("role", "system");
                put("content", "你是一个专业的旅行规划师。请根据用户的需求,生成详细的旅行行程方案。" +
                        "输出格式要求:\n" +
                        "1. 目的地\n" +
                        "2. 天数\n" +
                        "3. 预算分配\n" +
                        "4. 每日详细行程安排(包括时间、景点、餐饮、交通)\n" +
                        "5. 注意事项\n" +
                        "请用中文回复,内容要详细且实用。");
            }
        });

        messages.add(new HashMap<String, String>() {
            {
                put("role", "user");
                put("content", userMessage);
            }
        });

        return sendMessage(messages);
    }

    public String chatWithHistory(List<Map<String, String>> conversation) {
        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(new HashMap<String, String>() {
            {
                put("role", "system");
                put("content", "你是一个专业的旅行规划师。根据用户的旅行需求提供建议。\n" +
                        "如果用户追问或修改需求,请在之前的基础上调整行程。\n" +
                        "保持对话的连贯性,记住用户之前提到的偏好。");
            }
        });

        messages.addAll(conversation);

        return sendMessage(messages);
    }

    private String sendMessage(List<Map<String, String>> messages) {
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
                String responseBody = response.getBody();
                if (responseBody == null || responseBody.isEmpty()) {
                    return "抱歉,未能获取有效响应";
                }

                JsonNode root = objectMapper.readTree(responseBody);

                if (root.has("choices") && root.get("choices").isArray() && root.get("choices").size() > 0) {
                    JsonNode choice = root.get("choices").get(0);
                    if (choice.has("message") && choice.get("message").has("content")) {
                        return choice.get("message").get("content").asText();
                    }
                    if (choice.has("text")) {
                        return choice.get("text").asText();
                    }
                }

                if (root.has("output") && !root.get("output").isNull()) {
                    return root.get("output").asText();
                }

                if (root.has("reply") && !root.get("reply").isNull()) {
                    return root.get("reply").asText();
                }

                if (root.has("error")) {
                    JsonNode error = root.get("error");
                    if (error.has("message")) {
                        return "API错误: " + error.get("message").asText();
                    }
                    if (error.has("err_msg")) {
                        return "API错误: " + error.get("err_msg").asText();
                    }
                }

                return "抱歉,未能获取有效响应";
            } else {
                return "抱歉,AI服务暂时不可用,请稍后重试。状态码: " + response.getStatusCode();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉,发生错误:" + e.getMessage();
        }
    }
}