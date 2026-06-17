package com.ai.tourism.service;

import com.ai.tourism.entity.OperationLog;
import com.ai.tourism.mapper.OperationLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Async
    public void logOperation(Long userId, String username, String action, 
                            String apiPath, String params, String ip, String result) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setAction(action);
        log.setApiPath(apiPath);
        log.setParams(params);
        log.setIp(ip);
        log.setResult(result);
        log.setCreatedAt(LocalDateTime.now());
        operationLogMapper.insert(log);
    }

    public List<OperationLog> getLogs(Long userId, String startDate, String endDate, 
                                      int page, int size) {
        QueryWrapper<OperationLog> queryWrapper = new QueryWrapper<OperationLog>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("created_at", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("created_at", endDate);
        }
        queryWrapper.orderByDesc("created_at");
        return operationLogMapper.selectList(queryWrapper);
    }

    public long getLogCount(Long userId, String startDate, String endDate) {
        QueryWrapper<OperationLog> queryWrapper = new QueryWrapper<OperationLog>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("created_at", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("created_at", endDate);
        }
        return operationLogMapper.selectCount(queryWrapper);
    }
}