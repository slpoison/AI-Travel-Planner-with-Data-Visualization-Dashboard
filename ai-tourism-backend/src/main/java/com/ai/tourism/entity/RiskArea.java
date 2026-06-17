package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("risk_area")
public class RiskArea {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String areaName;

    private String riskLevel;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
