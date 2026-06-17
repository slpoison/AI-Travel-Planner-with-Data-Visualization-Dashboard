package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.Attraction;
import com.ai.tourism.service.AttractionCrawlerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crawler")
@CrossOrigin
public class AttractionCrawlerController {

    @Autowired
    private AttractionCrawlerService crawlerService;

    @GetMapping("/provinces")
    public Result<List<String>> getProvinces() {
        try {
            List<String> provinces = crawlerService.getProvinces();
            return Result.success(provinces);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/cities")
    public Result<List<String>> getCities(@RequestParam String province) {
        try {
            List<String> cities = crawlerService.getCities(province);
            return Result.success(cities);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/attractions/city")
    public Result<List<Attraction>> crawlByCity(@RequestParam String city) {
        try {
            List<Attraction> attractions = crawlerService.crawlAttractionsByCity(city);
            return Result.success(attractions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/attractions/province")
    public Result<List<Attraction>> crawlByProvince(@RequestParam String province) {
        try {
            List<Attraction> attractions = crawlerService.crawlAttractionsByProvince(province);
            return Result.success(attractions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/attractions/all")
    public Result<Map<String, List<Attraction>>> crawlAll() {
        try {
            Map<String, List<Attraction>> attractions = crawlerService.crawlAllAttractions();
            return Result.success(attractions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/save/province")
    public Result<String> saveByProvince(@RequestParam String province) {
        try {
            int count = crawlerService.crawlAndSaveAttractions(province);
            return Result.success("成功保存 " + count + " 个景点");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/save/all")
    public Result<String> saveAll() {
        try {
            int count = crawlerService.crawlAndSaveAllAttractions();
            return Result.success("成功保存 " + count + " 个景点");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}