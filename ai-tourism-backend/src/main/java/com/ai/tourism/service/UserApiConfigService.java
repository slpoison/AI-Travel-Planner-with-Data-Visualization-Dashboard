package com.ai.tourism.service;

import com.ai.tourism.entity.UserApiConfig;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ai.tourism.mapper.UserApiConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserApiConfigService {
    
    @Autowired
    private UserApiConfigMapper userApiConfigMapper;
    
    /**
     * 获取用户的API配置列表
     */
    public List<UserApiConfig> getUserConfigs(Long userId) {
        QueryWrapper<UserApiConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return userApiConfigMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取用户指定类型的API配置
     */
    public UserApiConfig getConfigByName(Long userId, String apiKeyName) {
        QueryWrapper<UserApiConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("api_key_name", apiKeyName);
        return userApiConfigMapper.selectOne(queryWrapper);
    }
    
    /**
     * 保存或更新API配置
     */
    public void saveOrUpdateConfig(UserApiConfig config) {
        // 检查是否已存在
        UserApiConfig existing = getConfigByName(config.getUserId(), config.getApiKeyName());
        
        if (existing != null) {
            // 更新
            config.setId(existing.getId());
            userApiConfigMapper.updateById(config);
        } else {
            // 新增
            config.setIsEnabled(1);
            userApiConfigMapper.insert(config);
        }
    }
    
    /**
     * 删除API配置
     */
    public void deleteConfig(Long id) {
        userApiConfigMapper.deleteById(id);
    }
    
    /**
     * 启用/禁用API配置
     */
    public void toggleEnable(Long id, Integer isEnabled) {
        UserApiConfig config = userApiConfigMapper.selectById(id);
        if (config != null) {
            config.setIsEnabled(isEnabled);
            userApiConfigMapper.updateById(config);
        }
    }
}
