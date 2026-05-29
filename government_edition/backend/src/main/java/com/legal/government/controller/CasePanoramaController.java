package com.legal.government.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.common.Result;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.CaseStage;
import com.legal.government.entity.CaseTimeNode;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.CaseStageService;
import com.legal.government.service.CaseTimeNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 案件全景地图控制器
 * 提供案件全流程可视化的API接口
 */
@RestController
@RequestMapping("/api/case-panorama")
public class CasePanoramaController {

    @Autowired
    private CaseStageService caseStageService;

    @Autowired
    private CaseTimeNodeService caseTimeNodeService;

    @Autowired
    private CaseInfoMapper caseInfoMapper;

    /**
     * 获取案件全景地图数据
     */
    @GetMapping("/{caseId}")
    public Result<Map<String, Object>> getCasePanorama(@PathVariable Long caseId) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询案件基本信息
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null) {
            return Result.error("案件不存在");
        }
        
        // 查询所有阶段
        List<CaseStage> stages = caseStageService.getStagesByCaseId(caseId);
        
        // 查询时间节点
        List<CaseTimeNode> timeNodes = caseTimeNodeService.getTimeNodesByCaseId(caseId);
        
        // 获取当前阶段
        CaseStage currentStage = caseStageService.getCurrentStage(caseId);
        
        // 查询有预警的节点
        List<CaseStage> warningStages = caseStageService.getWarningStages();
        
        result.put("caseInfo", caseInfo);
        result.put("stages", stages);
        result.put("timeNodes", timeNodes);
        result.put("currentStage", currentStage);
        result.put("warningStages", warningStages);
        
        return Result.success(result);
    }

    /**
     * 初始化案件阶段（创建新案件时调用）
     */
    @PostMapping("/init-stages/{caseId}")
    public Result<Void> initCaseStages(@PathVariable Long caseId, 
                                      @RequestParam String caseType) {
        try {
            caseStageService.initCaseStages(caseId, caseType);
            caseTimeNodeService.createTimeNodesForCase(caseId, caseType);
            return Result.success();
        } catch (Exception e) {
            return Result.error("初始化失败：" + e.getMessage());
        }
    }

    /**
     * 更新阶段状态
     */
    @PutMapping("/stage/{stageId}/status")
    public Result<Void> updateStageStatus(@PathVariable Long stageId, 
                                          @RequestParam String status) {
        try {
            caseStageService.updateStageStatus(stageId, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    /**
     * 阶段自查
     */
    @PostMapping("/stage/{stageId}/self-check")
    public Result<CaseStage> selfCheck(@PathVariable Long stageId,
                                       @RequestParam Long checkerId,
                                       @RequestParam String notes) {
        try {
            CaseStage stage = caseStageService.selfCheck(stageId, checkerId, notes);
            return Result.success(stage);
        } catch (Exception e) {
            return Result.error("自查提交失败：" + e.getMessage());
        }
    }

    /**
     * 完成阶段
     */
    @PutMapping("/stage/{stageId}/complete")
    public Result<Void> completeStage(@PathVariable Long stageId) {
        try {
            caseStageService.completeStage(stageId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("完成阶段失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有预警阶段
     */
    @GetMapping("/warnings")
    public Result<List<CaseStage>> getWarningStages() {
        List<CaseStage> warnings = caseStageService.getWarningStages();
        return Result.success(warnings);
    }

    /**
     * 获取案件阶段统计
     */
    @GetMapping("/statistics/{caseId}")
    public Result<List<CaseStage>> getStageStatistics(@PathVariable Long caseId) {
        List<CaseStage> stats = caseStageService.getStageStatistics(caseId);
        return Result.success(stats);
    }
}
