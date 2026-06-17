package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    /**
     * 获取实时天气
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentWeather(@RequestParam String city) {
        try {
            Map<String, Object> weather = weatherService.getCurrentWeather(city);
            if (weather != null) {
                return Result.success(weather);
            }
            return Result.error("获取天气失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取未来3天天气预报
     */
    @GetMapping("/3d")
    public Result<Map<String, Object>> getDailyWeather(@RequestParam String city) {
        try {
            Map<String, Object> weather = weatherService.getDailyWeather(city);
            if (weather != null) {
                return Result.success(weather);
            }
            return Result.error("获取天气预报失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取未来7天天气预报
     */
    @GetMapping("/7d")
    public Result<Map<String, Object>> getWeeklyWeather(@RequestParam String city) {
        try {
            Map<String, Object> weather = weatherService.getWeeklyWeather(city);
            if (weather != null) {
                return Result.success(weather);
            }
            return Result.error("获取天气预报失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取逐小时天气预报
     * @param city 城市名称
     * @param hours 预报小时数，支持 24h, 72h, 168h
     */
    @GetMapping("/hourly")
    public Result<Map<String, Object>> getHourlyWeather(
            @RequestParam String city,
            @RequestParam(defaultValue = "24h") String hours) {
        try {
            Map<String, Object> weather = weatherService.getHourlyWeather(city, hours);
            if (weather != null) {
                return Result.success(weather);
            }
            return Result.error("获取逐小时天气预报失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}