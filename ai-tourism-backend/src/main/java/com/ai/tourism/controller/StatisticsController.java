package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @GetMapping("/destination-ranking")
    public Result<List<Map<String, Object>>> getDestinationRanking() {
        try {
            return Result.success(statisticsService.getDestinationRanking());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/budget-distribution")
    public Result<List<Map<String, Object>>> getBudgetDistribution() {
        try {
            return Result.success(statisticsService.getBudgetDistribution());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/days-preference")
    public Result<List<Map<String, Object>>> getDaysPreference() {
        try {
            return Result.success(statisticsService.getDaysPreference());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/top-attractions")
    public Result<List<Map<String, Object>>> getTopAttractions() {
        try {
            return Result.success(statisticsService.getTopAttractions());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/monthly-trend")
    public Result<List<Map<String, Object>>> getMonthlyTrend() {
        try {
            return Result.success(statisticsService.getMonthlyTrend());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/travel-type")
    public Result<List<Map<String, Object>>> getTravelType() {
        try {
            return Result.success(statisticsService.getTravelTypeDistribution());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
