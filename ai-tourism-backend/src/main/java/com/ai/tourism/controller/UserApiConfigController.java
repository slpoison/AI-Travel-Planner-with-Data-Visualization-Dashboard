package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.UserApiConfig;
import com.ai.tourism.service.UserApiConfigService;
import com.ai.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/user-api-config")
public class UserApiConfigController {
    
    @Autowired
    private UserApiConfigService userApiConfigService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 获取当前用户的API配置列表
     */
    @GetMapping
    public Result<?> getUserConfigs(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token.substring(7));
            List<UserApiConfig> configs = userApiConfigService.getUserConfigs(userId);
            
            // 隐藏敏感的API Key信息
            configs.forEach(config -> {
                if (config.getApiKey() != null && config.getApiKey().length() > 8) {
                    config.setApiKey(config.getApiKey().substring(0, 4) + "****" + 
                                   config.getApiKey().substring(config.getApiKey().length() - 4));
                }
            });
            
            return Result.success(configs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 保存或更新API配置
     */
    @PostMapping
    public Result<?> saveConfig(@RequestBody UserApiConfig config, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token.substring(7));
            config.setUserId(userId);
            
            userApiConfigService.saveOrUpdateConfig(config);
            return Result.success("配置保存成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除API配置
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteConfig(@PathVariable Long id) {
        try {
            userApiConfigService.deleteConfig(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 启用/禁用API配置
     */
    @PutMapping("/{id}/toggle")
    public Result<?> toggleEnable(@PathVariable Long id, @RequestParam Integer isEnabled) {
        try {
            userApiConfigService.toggleEnable(id, isEnabled);
            return Result.success("操作成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
