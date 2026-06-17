package com.ai.tourism.service;

import com.ai.tourism.entity.TravelHistory;
import com.ai.tourism.mapper.TravelHistoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ItineraryService {
    
    @Autowired
    private TravelHistoryMapper travelHistoryMapper;
    
    public TravelHistory saveItinerary(TravelHistory history) {
        history.setCreatedAt(LocalDateTime.now());
        history.setUpdatedAt(LocalDateTime.now());
        if (history.getStatus() == null) {
            history.setStatus("DRAFT");
        }
        travelHistoryMapper.insert(history);
        return history;
    }
    
    public List<TravelHistory> getUserHistory(Long userId) {
        QueryWrapper<TravelHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return travelHistoryMapper.selectList(queryWrapper);
    }
    
    public TravelHistory getHistoryById(Long id) {
        return travelHistoryMapper.selectById(id);
    }
    
    public void deleteHistory(Long id) {
        travelHistoryMapper.deleteById(id);
    }
    
    public TravelHistory updateHistory(Long id, TravelHistory history) {
        history.setId(id);
        history.setUpdatedAt(LocalDateTime.now());
        travelHistoryMapper.updateById(history);
        return history;
    }
    
    public Page<TravelHistory> getAllItineraries(int page, int size) {
        Page<TravelHistory> pageInfo = new Page<>(page, size);
        QueryWrapper<TravelHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");
        return travelHistoryMapper.selectPage(pageInfo, queryWrapper);
    }
}
