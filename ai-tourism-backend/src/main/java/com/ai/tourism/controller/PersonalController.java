package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.PersonalStats;
import com.ai.tourism.service.PersonalStatsService;
import com.ai.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personal")
@CrossOrigin
public class PersonalController {

    @Autowired
    private PersonalStatsService personalStatsService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getPersonalStats(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.replace("Bearer ", "");
                Long userId = jwtUtil.getUserIdFromToken(token);
                Map<String, Object> stats = personalStatsService.getPersonalStats(userId);
                return Result.success(stats);
            }
            return Result.error("未登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/trend")
    public Result<List<PersonalStats>> getPersonalTrend(
            @RequestParam(defaultValue = "30") int days,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.replace("Bearer ", "");
                Long userId = jwtUtil.getUserIdFromToken(token);
                LocalDate endDate = LocalDate.now();
                LocalDate startDate = endDate.minusDays(days);
                List<PersonalStats> stats = personalStatsService.getStatsByDateRange(userId, startDate, endDate);
                return Result.success(stats);
            }
            return Result.error("未登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}