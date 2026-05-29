package com.legal.government.controller;

import com.legal.government.entity.SupervisionCase;
import com.legal.government.entity.SupervisionStageNode;
import com.legal.government.mapper.SupervisionStageNodeMapper;
import com.legal.government.service.SupervisionCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 协同监督案件控制器
 * 提供公检法协同办案流程监督的API接口
 */
@RestController
@RequestMapping("/api/supervision")
public class SupervisionController {
    
    @Autowired
    private SupervisionCaseService supervisionCaseService;
    
    @Autowired
    private SupervisionStageNodeMapper stageNodeMapper;
    
    /**
     * 获取监督案件列表
     */
    @GetMapping("/case/list")
    public Result<List<SupervisionCase>> getCaseList(
            @RequestParam(required = false) Long handlerId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String warningLevel,
            @RequestParam(required = false) String overallStatus,
            @RequestParam(required = false) String caseType) {
        
        Map<String, Object> params = Map.of(
                "handlerId", handlerId != null ? handlerId : "",
                "deptId", deptId != null ? deptId : "",
                "warningLevel", warningLevel != null ? warningLevel : "",
                "overallStatus", overallStatus != null ? overallStatus : "",
                "caseType", caseType != null ? caseType : ""
        );
        
        List<SupervisionCase> cases = supervisionCaseService.getSupervisionCaseList(params);
        return Result.success(cases);
    }
    
    /**
     * 获取监督案件详情
     */
    @GetMapping("/case/{id}")
    public Result<SupervisionCase> getCaseDetail(@PathVariable Long id) {
        SupervisionCase supervisionCase = supervisionCaseService.getSupervisionCaseDetail(id);
        return Result.success(supervisionCase);
    }
    
    /**
     * 创建监督案件
     */
    @PostMapping("/case")
    public Result<SupervisionCase> createCase(@RequestBody SupervisionCase supervisionCase) {
        SupervisionCase result = supervisionCaseService.createSupervisionCase(supervisionCase);
        return Result.success(result);
    }
    
    /**
     * 更新监督案件
     */
    @PutMapping("/case/{id}")
    public Result<Void> updateCase(@PathVariable Long id, @RequestBody SupervisionCase supervisionCase) {
        supervisionCase.setId(id);
        supervisionCaseService.updateSupervisionCase(supervisionCase);
        return Result.success();
    }
    
    /**
     * 获取预警案件列表
     */
    @GetMapping("/case/warning")
    public Result<List<SupervisionCase>> getWarningCases() {
        List<SupervisionCase> cases = supervisionCaseService.getWarningCases();
        return Result.success(cases);
    }
    
    /**
     * 获取即将超期案件
     */
    @GetMapping("/case/expiring")
    public Result<List<SupervisionCase>> getExpiringCases(
            @RequestParam(defaultValue = "7") int daysAhead) {
        List<SupervisionCase> cases = supervisionCaseService.getExpiringCases(daysAhead);
        return Result.success(cases);
    }
    
    /**
     * 发起督办
     */
    @PostMapping("/case/{id}/supervise")
    public Result<Void> startSupervision(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String note = params.get("note");
        supervisionCaseService.startSupervision(id, note);
        return Result.success();
    }
    
    /**
     * 结束督办
     */
    @PostMapping("/case/{id}/end-supervision")
    public Result<Void> endSupervision(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String note = params.get("note");
        supervisionCaseService.endSupervision(id, note);
        return Result.success();
    }
    
    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = supervisionCaseService.getStatistics();
        return Result.success(stats);
    }
    
    /**
     * 获取案件的时间轴数据
     */
    @GetMapping("/case/{id}/timeline")
    public Result<List<SupervisionStageNode>> getTimeline(@PathVariable Long id) {
        List<SupervisionStageNode> nodes = stageNodeMapper.selectBySupervisionCaseId(id);
        return Result.success(nodes);
    }
    
    /**
     * 获取公检法全流程监督视图数据
     */
    @GetMapping("/case/{id}/full-timeline")
    public Result<Map<String, Object>> getFullTimeline(@PathVariable Long id) {
        SupervisionCase supervisionCase = supervisionCaseService.getSupervisionCaseDetail(id);
        List<SupervisionStageNode> nodes = stageNodeMapper.selectBySupervisionCaseId(id);
        
        // 按阶段分组
        Map<String, List<SupervisionStageNode>> stageMap = new java.util.LinkedHashMap<>();
        for (SupervisionStageNode node : nodes) {
            stageMap.computeIfAbsent(node.getStageType(), k -> new java.util.ArrayList<>()).add(node);
        }
        
        return Result.success(Map.of(
                "case", supervisionCase,
                "stages", stageMap,
                "nodes", nodes
        ));
    }
    
    /**
     * 根据案件编号获取或创建监督案件
     */
    @GetMapping("/case/by-case-no")
    public Result<SupervisionCase> getOrCreateByCaseNo(
            @RequestParam String caseNo,
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String caseName) {
        SupervisionCase supervisionCase = supervisionCaseService.getOrCreateByCaseNo(caseNo, caseId, caseName);
        return Result.success(supervisionCase);
    }
    
    /**
     * 重新计算预警状态
     */
    @PostMapping("/calculate-warning")
    public Result<Void> calculateWarningLevels() {
        supervisionCaseService.calculateWarningLevels();
        return Result.success();
    }
}
