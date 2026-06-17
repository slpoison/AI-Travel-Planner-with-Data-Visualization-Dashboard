package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_api_config")
public class UserApiConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String apiKeyName;  // API名称: DEEPSEEK, AMAP, BAIDU等
    
    private String apiKey;      // API密钥
    
    private String apiSecret;   // API密钥（可选）
    
    private String apiUrl;      // API地址（可选）
    
    private Integer isEnabled;  // 是否启用: 0-禁用, 1-启用
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
