package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.service.BaiduMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/map")
@CrossOrigin
public class MapController {

    @Autowired
    private BaiduMapService baiduMapService;

    /**
     * 地址转经纬度
     */
    @GetMapping("/geocode")
    public Result<Map<String, Double>> geocode(@RequestParam String address) {
        try {
            Map<String, Double> coords = baiduMapService.geocode(address);
            if (coords != null) {
                return Result.success(coords);
            }
            return Result.error("地理编码失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 经纬度转地址
     */
    @GetMapping("/reverse-geocode")
    public Result<String> reverseGeocode(@RequestParam double lat, @RequestParam double lng) {
        try {
            String address = baiduMapService.reverseGeocode(lat, lng);
            if (address != null) {
                return Result.success(address);
            }
            return Result.error("逆地理编码失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索景点
     */
    @GetMapping("/attractions")
    public Result<Map<String, Object>> searchAttractions(
            @RequestParam String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = baiduMapService.searchAttractions(city, keyword != null ? keyword : "", pageSize);
            if (result != null) {
                return Result.success(result);
            }
            return Result.error("搜索景点失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索酒店
     */
    @GetMapping("/hotels")
    public Result<Map<String, Object>> searchHotels(
            @RequestParam String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = baiduMapService.searchHotels(city, keyword != null ? keyword : "", pageSize);
            if (result != null) {
                return Result.success(result);
            }
            return Result.error("搜索酒店失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索美食
     */
    @GetMapping("/restaurants")
    public Result<Map<String, Object>> searchRestaurants(
            @RequestParam String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = baiduMapService.searchRestaurants(city, keyword != null ? keyword : "", pageSize);
            if (result != null) {
                return Result.success(result);
            }
            return Result.error("搜索美食失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}