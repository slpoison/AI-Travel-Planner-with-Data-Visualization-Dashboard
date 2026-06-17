package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("api_call_log")
public class ApiCallLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String apiType;

    private String apiPath;

    private String method;

    private Long responseTime;

    private Integer statusCode;

    private String endpoint;

    private Integer callCount;

    private Double cost;

    private LocalDateTime createdAt;
}