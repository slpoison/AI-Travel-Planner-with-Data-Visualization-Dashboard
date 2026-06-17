package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.OperationLog;
import com.ai.tourism.service.ApiCallLogService;
import com.ai.tourism.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin
public class LogController {

    @Autowired
    private LogService logService;

    @Autowired
    private ApiCallLogService apiCallLogService;

    @GetMapping("/operations")
    public Result<Map<String, Object>> getOperationLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            List<OperationLog> logs = logService.getLogs(userId, startDate, endDate, page, size);
            long total = logService.getLogCount(userId, startDate, endDate);

            Map<String, Object> result = new HashMap<>();
            result.put("logs", logs);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/api-calls")
    public Result<Map<String, Object>> getApiCallLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            Map<String, Object> stats = apiCallLogService.getApiCallStats(userId, startDate, endDate);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/api-calls/popular")
    public Result<List<Map<String, Object>>> getPopularApis() {
        try {
            List<Map<String, Object>> popularApis = apiCallLogService.getPopularApis();
            return Result.success(popularApis);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}