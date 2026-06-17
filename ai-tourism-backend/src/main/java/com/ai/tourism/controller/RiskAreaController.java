package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.RiskArea;
import com.ai.tourism.service.RiskAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RiskAreaController {

    @Autowired
    private RiskAreaService riskAreaService;

    @GetMapping("/public/risk-areas")
    public Result<List<RiskArea>> getPublicRiskAreas() {
        try {
            List<RiskArea> riskAreas = riskAreaService.getAllRiskAreas();
            return Result.success(riskAreas);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/admin/risk-areas")
    public Result<List<RiskArea>> getAllRiskAreas() {
        try {
            List<RiskArea> riskAreas = riskAreaService.getAllRiskAreas();
            return Result.success(riskAreas);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/admin/risk-areas/{id}")
    public Result<RiskArea> getRiskAreaById(@PathVariable Long id) {
        try {
            RiskArea riskArea = riskAreaService.getRiskAreaById(id);
            if (riskArea == null) {
                return Result.error("高危地区不存在");
            }
            return Result.success(riskArea);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/admin/risk-areas")
    public Result<RiskArea> createRiskArea(@RequestBody Map<String, String> request) {
        try {
            String areaName = request.get("areaName");
            String riskLevel = request.get("riskLevel");
            String remark = request.get("remark");

            if (areaName == null || areaName.isEmpty()) {
                return Result.error("地区名称不能为空");
            }
            if (riskLevel == null || riskLevel.isEmpty()) {
                return Result.error("风险等级不能为空");
            }

            RiskArea existing = riskAreaService.getRiskAreaByName(areaName);
            if (existing != null) {
                return Result.error("该地区已存在");
            }

            RiskArea riskArea = riskAreaService.createRiskArea(areaName, riskLevel, remark);
            return Result.success(riskArea);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/admin/risk-areas/{id}")
    public Result<?> updateRiskArea(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String areaName = request.get("areaName");
            String riskLevel = request.get("riskLevel");
            String remark = request.get("remark");

            boolean success = riskAreaService.updateRiskArea(id, areaName, riskLevel, remark);
            if (success) {
                return Result.success("更新成功");
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/risk-areas/{id}")
    public Result<?> deleteRiskArea(@PathVariable Long id) {
        try {
            boolean success = riskAreaService.deleteRiskArea(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
