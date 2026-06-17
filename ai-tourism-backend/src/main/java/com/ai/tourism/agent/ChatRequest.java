package com.ai.tourism.agent;

import lombok.Data;
import java.util.List;

@Data
public class ChatRequest {
    private String model;
    private List<ChatMessage> messages;
    private double temperature;
    private int maxTokens;
    
    public ChatRequest() {
        this.temperature = 0.7;
        this.maxTokens = 2000;
    }
}
