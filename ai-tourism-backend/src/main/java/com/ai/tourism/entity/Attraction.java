package com.ai.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attraction")
public class Attraction {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String city;

    private String address;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String category;

    private BigDecimal rating;

    private BigDecimal ticketPrice;

    private String description;

    private String imageUrl;

    private Integer visitDuration;

    private LocalDateTime createdAt;
}