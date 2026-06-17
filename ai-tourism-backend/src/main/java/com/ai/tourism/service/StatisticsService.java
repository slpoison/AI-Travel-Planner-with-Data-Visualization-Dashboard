package com.ai.tourism.service;

import com.ai.tourism.mapper.TravelHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private TravelHistoryMapper travelHistoryMapper;
    
    public List<Map<String, Object>> getDestinationRanking() {
        String sql = "SELECT destination, COUNT(*) as count FROM travel_history GROUP BY destination ORDER BY count DESC LIMIT 10";
        return jdbcTemplate.queryForList(sql);
    }
    
    public List<Map<String, Object>> getBudgetDistribution() {
        String sql = "SELECT " +
                    "CASE " +
                    "WHEN budget < 1000 THEN '<1000' " +
                    "WHEN budget BETWEEN 1000 AND 3000 THEN '1000-3000' " +
                    "ELSE '>3000' " +
                    "END as budget_range, " +
                    "COUNT(*) as count " +
                    "FROM travel_history GROUP BY budget_range";
        return jdbcTemplate.queryForList(sql);
    }
    
    public List<Map<String, Object>> getDaysPreference() {
        String sql = "SELECT days, COUNT(*) as count FROM travel_history GROUP BY days ORDER BY days";
        return jdbcTemplate.queryForList(sql);
    }
    
    public List<Map<String, Object>> getTopAttractions() {
        String sql = "SELECT name, rating, city FROM attraction ORDER BY rating DESC LIMIT 10";
        return jdbcTemplate.queryForList(sql);
    }
    
    public List<Map<String, Object>> getMonthlyTrend() {
        String sql = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count " +
                    "FROM travel_history GROUP BY month ORDER BY month";
        return jdbcTemplate.queryForList(sql);
    }
    
    public List<Map<String, Object>> getTravelTypeDistribution() {
        // 从preferences字段中提取出行类型统计
        String sql = "SELECT " +
                    "CASE " +
                    "WHEN preferences LIKE '%独自%' THEN '独自旅行' " +
                    "WHEN preferences LIKE '%情侣%' OR preferences LIKE '%夫妻%' THEN '情侣出行' " +
                    "WHEN preferences LIKE '%家庭%' OR preferences LIKE '%亲子%' THEN '家庭出游' " +
                    "WHEN preferences LIKE '%朋友%' OR preferences LIKE '%团队%' THEN '朋友组团' " +
                    "ELSE '其他' " +
                    "END as travel_type, " +
                    "COUNT(*) as count " +
                    "FROM travel_history GROUP BY travel_type";
        return jdbcTemplate.queryForList(sql);
    }
}
