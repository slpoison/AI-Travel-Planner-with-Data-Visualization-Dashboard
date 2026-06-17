package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.Attraction;
import com.ai.tourism.service.AttractionService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
@CrossOrigin
public class AttractionController {
    
    @Autowired
    private AttractionService attractionService;
    
    @GetMapping
    public Result<Page<Attraction>> getAttractions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category) {
        try {
            Page<Attraction> result = attractionService.getAttractions(page, size, city, category);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result<Attraction> getAttraction(@PathVariable Long id) {
        try {
            Attraction attraction = attractionService.getAttractionById(id);
            if (attraction == null) {
                return Result.error("景点不存在");
            }
            return Result.success(attraction);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/search")
    public Result<List<Attraction>> search(@RequestParam String keyword) {
        try {
            List<Attraction> attractions = attractionService.searchAttractions(keyword);
            return Result.success(attractions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping
    public Result<Attraction> addAttraction(@RequestBody Attraction attraction) {
        try {
            Attraction result = attractionService.addAttraction(attraction);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<Attraction> updateAttraction(@PathVariable Long id, @RequestBody Attraction attraction) {
        try {
            Attraction result = attractionService.updateAttraction(id, attraction);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<?> deleteAttraction(@PathVariable Long id) {
        try {
            attractionService.deleteAttraction(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
