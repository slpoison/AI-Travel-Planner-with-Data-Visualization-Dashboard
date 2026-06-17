package com.ai.tourism.service;

import com.ai.tourism.entity.SystemConfig;
import com.ai.tourism.mapper.SystemConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    public Map<String, String> getAllConfigs() {
        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        Map<String, String> configMap = new HashMap<>();
        for (SystemConfig config : configs) {
            configMap.put(config.getConfigKey(), config.getConfigValue());
        }
        return configMap;
    }

    public String getConfigValue(String key) {
        QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("config_key", key);
        SystemConfig config = systemConfigMapper.selectOne(queryWrapper);
        return config != null ? config.getConfigValue() : null;
    }

    public String getConfigValue(String key, String defaultValue) {
        String value = getConfigValue(key);
        return value != null ? value : defaultValue;
    }

    public boolean updateConfig(String key, String value) {
        QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("config_key", key);
        SystemConfig config = systemConfigMapper.selectOne(queryWrapper);

        if (config != null) {
            config.setConfigValue(value);
            config.setUpdatedAt(LocalDateTime.now());
            return systemConfigMapper.updateById(config) > 0;
        }
        return false;
    }

    public boolean addConfig(SystemConfig config) {
        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());
        return systemConfigMapper.insert(config) > 0;
    }

    public List<SystemConfig> getConfigsByType(String type) {
        QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("config_type", type);
        return systemConfigMapper.selectList(queryWrapper);
    }
}