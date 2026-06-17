package com.ai.tourism.service;

import com.ai.tourism.entity.PersonalStats;
import com.ai.tourism.entity.User;
import com.ai.tourism.mapper.PersonalStatsMapper;
import com.ai.tourism.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PersonalStatsService {

    @Autowired
    private PersonalStatsMapper personalStatsMapper;

    @Autowired
    private UserMapper userMapper;

    public Map<String, Object> getPersonalStats(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        QueryWrapper<PersonalStats> queryWrapper = new QueryWrapper<PersonalStats>();
        queryWrapper.eq("user_id", userId);
        List<PersonalStats> statsList = personalStatsMapper.selectList(queryWrapper);
        
        int totalPlans = statsList.size();
        double totalBudget = statsList.stream()
            .mapToDouble(s -> s.getTotalBudget() != null ? s.getTotalBudget() : 0)
            .sum();
        
        result.put("totalPlans", totalPlans);
        result.put("totalBudget", totalBudget);
        result.put("avgBudget", totalPlans > 0 ? totalBudget / totalPlans : 0);
        
        User user = userMapper.selectById(userId);
        if (user != null) {
            result.put("username", user.getUsername());
            result.put("joinDate", user.getCreatedAt());
        }
        
        return result;
    }

    public List<PersonalStats> getStatsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        QueryWrapper<PersonalStats> queryWrapper = new QueryWrapper<PersonalStats>();
        queryWrapper.eq("user_id", userId)
            .ge("stat_date", startDate)
            .le("stat_date", endDate)
            .orderByAsc("stat_date");
        return personalStatsMapper.selectList(queryWrapper);
    }

    public void recordPlan(Long userId, Double budget, String destination) {
        LocalDate today = LocalDate.now();
        
        QueryWrapper<PersonalStats> queryWrapper = new QueryWrapper<PersonalStats>();
        queryWrapper.eq("user_id", userId).eq("stat_date", today);
        PersonalStats stats = personalStatsMapper.selectOne(queryWrapper);
        
        if (stats == null) {
            stats = new PersonalStats();
            stats.setUserId(userId);
            stats.setStatDate(today);
            stats.setPlanCount(1);
            stats.setTotalBudget(budget != null ? budget : 0);
            stats.setCreatedAt(LocalDateTime.now());
            personalStatsMapper.insert(stats);
        } else {
            stats.setPlanCount(stats.getPlanCount() + 1);
            if (budget != null) {
                stats.setTotalBudget(stats.getTotalBudget() + budget);
            }
            stats.setUpdatedAt(LocalDateTime.now());
            personalStatsMapper.updateById(stats);
        }
    }

    public Map<String, Object> getUserTrend(Long userId, int days) {
        Map<String, Object> result = new HashMap<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        QueryWrapper<PersonalStats> queryWrapper = new QueryWrapper<PersonalStats>();
        queryWrapper.eq("user_id", userId)
            .ge("stat_date", startDate)
            .orderByAsc("stat_date");
        
        List<PersonalStats> statsList = personalStatsMapper.selectList(queryWrapper);
        result.put("trend", statsList);
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        
        return result;
    }
}