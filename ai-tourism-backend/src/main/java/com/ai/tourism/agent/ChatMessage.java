package com.ai.tourism.agent;

import lombok.Data;
import java.util.List;

@Data
public class ChatMessage {
    private String role;  // system, user, assistant
    private String content;
    
    public ChatMessage() {}
    
    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }
}
