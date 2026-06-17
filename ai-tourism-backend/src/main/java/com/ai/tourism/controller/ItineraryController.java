package com.ai.tourism.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.TravelHistory;
import com.ai.tourism.service.ItineraryService;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/itinerary")
@CrossOrigin
public class ItineraryController {

    @Autowired
    private ItineraryService itineraryService;

    @GetMapping
    public Result<?> getItineraries(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            if (userId != null) {
                // 按用户ID查询
                List<TravelHistory> history = itineraryService.getUserHistory(userId);
                return Result.success(history);
            } else {
                // 分页查询所有行程
                com.baomidou.mybatisplus.extension.plugins.pagination.Page<TravelHistory> result = itineraryService
                        .getAllItineraries(page, size);
                return Result.success(result);
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Autowired
    private ObjectMapper objectMapper;
    
    @PostMapping
    public Result<TravelHistory> saveItinerary(@RequestBody TravelHistory history) {
        try {
            // 确保itinerary是有效的JSON格式
            String itinerary = history.getItinerary();
            if (itinerary != null && !itinerary.trim().isEmpty()) {
                // 检查是否是有效JSON
                if (!isValidJson(itinerary)) {
                    // 包装成JSON
                    history.setItinerary(objectMapper.writeValueAsString(
                        java.util.Collections.singletonMap("content", itinerary)
                    ));
                }
            } else {
                // 默认空JSON
                history.setItinerary("{}");
            }
            
            TravelHistory result = itineraryService.saveItinerary(history);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
    
    private boolean isValidJson(String json) {
        try {
            objectMapper.readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @GetMapping("/history")
    public Result<List<TravelHistory>> getHistory(@RequestParam Long userId) {
        try {
            List<TravelHistory> history = itineraryService.getUserHistory(userId);
            return Result.success(history);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<TravelHistory> getDetail(@PathVariable Long id) {
        try {
            TravelHistory history = itineraryService.getHistoryById(id);
            if (history == null) {
                return Result.error("行程不存在");
            }
            return Result.success(history);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<TravelHistory> updateItinerary(@PathVariable Long id, @RequestBody TravelHistory history) {
        try {
            TravelHistory result = itineraryService.updateHistory(id, history);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteItinerary(@PathVariable Long id) {
        try {
            itineraryService.deleteHistory(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<TravelHistory> updateStatus(@PathVariable Long id, @RequestBody TravelHistory history) {
        try {
            TravelHistory existing = itineraryService.getHistoryById(id);
            if (existing == null) {
                return Result.error("行程不存在");
            }
            existing.setStatus(history.getStatus());
            existing.setUpdatedAt(java.time.LocalDateTime.now());
            TravelHistory result = itineraryService.updateHistory(id, existing);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
