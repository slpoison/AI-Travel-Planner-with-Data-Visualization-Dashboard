package com.ai.tourism;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.ai.tourism.mapper")
@EnableScheduling
@EnableAsync
public class AiTourismApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiTourismApplication.class, args);
    }
}
/* 管理员账号密码 账号：admin 密码：123456 */