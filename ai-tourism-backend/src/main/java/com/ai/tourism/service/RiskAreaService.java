package com.ai.tourism.service;

import com.ai.tourism.entity.RiskArea;
import com.ai.tourism.mapper.RiskAreaMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RiskAreaService {

    @Autowired
    private RiskAreaMapper riskAreaMapper;

    public List<RiskArea> getAllRiskAreas() {
        return riskAreaMapper.selectList(
            new QueryWrapper<RiskArea>().orderByDesc("created_at")
        );
    }

    public RiskArea getRiskAreaById(Long id) {
        return riskAreaMapper.selectById(id);
    }

    public RiskArea getRiskAreaByName(String areaName) {
        return riskAreaMapper.selectOne(
            new QueryWrapper<RiskArea>().eq("area_name", areaName)
        );
    }

    public boolean isRiskArea(String areaName) {
        QueryWrapper<RiskArea> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("area_name", areaName);
        return riskAreaMapper.selectCount(queryWrapper) > 0;
    }

    public RiskArea createRiskArea(String areaName, String riskLevel, String remark) {
        RiskArea riskArea = new RiskArea();
        riskArea.setAreaName(areaName);
        riskArea.setRiskLevel(riskLevel);
        riskArea.setRemark(remark);
        riskArea.setCreatedAt(LocalDateTime.now());
        riskArea.setUpdatedAt(LocalDateTime.now());
        riskAreaMapper.insert(riskArea);
        return riskArea;
    }

    public boolean updateRiskArea(Long id, String areaName, String riskLevel, String remark) {
        RiskArea riskArea = riskAreaMapper.selectById(id);
        if (riskArea != null) {
            if (areaName != null) riskArea.setAreaName(areaName);
            if (riskLevel != null) riskArea.setRiskLevel(riskLevel);
            if (remark != null) riskArea.setRemark(remark);
            riskArea.setUpdatedAt(LocalDateTime.now());
            return riskAreaMapper.updateById(riskArea) > 0;
        }
        return false;
    }

    public boolean deleteRiskArea(Long id) {
        return riskAreaMapper.deleteById(id) > 0;
    }
}
