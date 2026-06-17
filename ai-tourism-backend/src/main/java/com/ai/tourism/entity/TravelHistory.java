package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("travel_history")
public class TravelHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String destination;
    
    private Integer days;
    
    private BigDecimal budget;
    
    private String preferences;
    
    private String itinerary;
    
    private String status;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
