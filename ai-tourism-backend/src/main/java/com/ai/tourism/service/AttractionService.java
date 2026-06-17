package com.ai.tourism.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ai.tourism.entity.Attraction;
import com.ai.tourism.mapper.AttractionMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

@Service
public class AttractionService {

    @Autowired
    private AttractionMapper attractionMapper;

    public Page<Attraction> getAttractions(int page, int size, String city, String category) {
        Page<Attraction> pageInfo = new Page<>(page, size);
        QueryWrapper<Attraction> queryWrapper = new QueryWrapper<>();

        if (city != null && !city.isEmpty()) {
            queryWrapper.eq("city", city);
        }
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }

        queryWrapper.orderByDesc("rating");
        return attractionMapper.selectPage(pageInfo, queryWrapper);
    }

    public List<Attraction> getAttractionsByCity(String city) {
        QueryWrapper<Attraction> queryWrapper = new QueryWrapper<>();
        if (city != null && !city.isEmpty()) {
            queryWrapper.eq("city", city);
        }
        queryWrapper.orderByDesc("rating");
        return attractionMapper.selectList(queryWrapper);
    }

    public List<Attraction> getAllAttractions() {
        QueryWrapper<Attraction> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("rating");
        return attractionMapper.selectList(queryWrapper);
    }

    public Attraction getAttractionById(Long id) {
        return attractionMapper.selectById(id);
    }

    public List<Attraction> searchAttractions(String keyword) {
        QueryWrapper<Attraction> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("name", keyword)
                .or()
                .like("description", keyword);
        return attractionMapper.selectList(queryWrapper);
    }

    public Attraction addAttraction(Attraction attraction) {
        attraction.setCreatedAt(LocalDateTime.now());
        attractionMapper.insert(attraction);
        return attraction;
    }

    public Attraction updateAttraction(Long id, Attraction attraction) {
        Attraction existing = attractionMapper.selectById(id);
        if (existing != null) {
            attraction.setId(id);
            attraction.setCreatedAt(existing.getCreatedAt());
            attractionMapper.updateById(attraction);
        }
        return attraction;
    }

    public void deleteAttraction(Long id) {
        attractionMapper.deleteById(id);
    }
}