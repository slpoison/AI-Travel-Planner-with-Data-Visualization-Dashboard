package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.SystemConfig;
import com.ai.tourism.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@CrossOrigin
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping("/config")
    public Result<Map<String, String>> getAllConfigs() {
        try {
            return Result.success(systemConfigService.getAllConfigs());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/config/{key}")
    public Result<String> getConfig(@PathVariable String key) {
        try {
            String value = systemConfigService.getConfigValue(key);
            return Result.success(value);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/config/type/{type}")
    public Result<List<SystemConfig>> getConfigsByType(@PathVariable String type) {
        try {
            return Result.success(systemConfigService.getConfigsByType(type));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/config/{key}")
    public Result<?> updateConfig(@PathVariable String key, @RequestBody Map<String, String> request) {
        try {
            String value = request.get("value");
            if (value == null) {
                return Result.error("配置值不能为空");
            }

            boolean success = systemConfigService.updateConfig(key, value);
            if (success) {
                return Result.success("配置更新成功");
            } else {
                return Result.error("配置更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/config")
    public Result<?> addConfig(@RequestBody SystemConfig config) {
        try {
            boolean success = systemConfigService.addConfig(config);
            if (success) {
                return Result.success("配置添加成功");
            } else {
                return Result.error("配置添加失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/ai/params")
    public Result<Map<String, String>> getAiParams() {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("temperature", systemConfigService.getConfigValue("ai_temperature", "0.7"));
            params.put("maxTokens", systemConfigService.getConfigValue("ai_max_tokens", "2000"));
            params.put("model", systemConfigService.getConfigValue("ai_model", "deepseek-chat"));
            params.put("maxConversationTurns", systemConfigService.getConfigValue("max_conversation_turns", "20"));
            return Result.success(params);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/daily-limit/{userId}")
    public Result<Boolean> checkDailyLimit(@PathVariable Long userId) {
        try {
            return Result.success(true);
        } catch (Exception e) {
            return Result.success(true);
        }
    }
}