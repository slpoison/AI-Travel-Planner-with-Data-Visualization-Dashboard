package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("personal_stats")
public class PersonalStats {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private LocalDate statDate;

    private Integer planCount;

    private Double totalBudget;

    private String favoriteDestination;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}