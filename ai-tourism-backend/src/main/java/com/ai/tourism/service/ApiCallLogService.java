package com.ai.tourism.service;

import com.ai.tourism.entity.ApiCallLog;
import com.ai.tourism.mapper.ApiCallLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApiCallLogService {

    @Autowired
    private ApiCallLogMapper apiCallLogMapper;

    @Async
    public void logApiCall(Long userId, String apiPath, String method, 
                          Long responseTime, Integer statusCode) {
        ApiCallLog log = new ApiCallLog();
        log.setUserId(userId);
        log.setApiPath(apiPath);
        log.setMethod(method);
        log.setResponseTime(responseTime);
        log.setStatusCode(statusCode);
        log.setCreatedAt(LocalDateTime.now());
        apiCallLogMapper.insert(log);
    }

    public Map<String, Object> getApiCallStats(Long userId, String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        
        QueryWrapper<ApiCallLog> queryWrapper = new QueryWrapper<ApiCallLog>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("created_at", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("created_at", endDate);
        }
        
        long totalCalls = apiCallLogMapper.selectCount(queryWrapper);
        
        List<ApiCallLog> logs = apiCallLogMapper.selectList(queryWrapper);
        long totalResponseTime = logs.stream()
            .mapToLong(l -> l.getResponseTime() != null ? l.getResponseTime() : 0)
            .sum();
        
        result.put("totalCalls", totalCalls);
        result.put("avgResponseTime", totalCalls > 0 ? totalResponseTime / totalCalls : 0);
        result.put("logs", logs);
        
        return result;
    }

    public List<Map<String, Object>> getPopularApis() {
        return apiCallLogMapper.getPopularApis();
    }

    public long getTotalApiCalls() {
        return apiCallLogMapper.selectCount(null);
    }

    public Map<String, Object> getApiCallTrend(String period) {
        Map<String, Object> result = new HashMap<>();
        List<ApiCallLog> logs = apiCallLogMapper.selectList(new QueryWrapper<ApiCallLog>().orderByAsc("created_at"));
        result.put("trend", logs);
        return result;
    }
}