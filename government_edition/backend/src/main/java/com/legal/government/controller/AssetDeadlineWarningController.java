package com.legal.government.controller;

import com.legal.government.entity.AssetDeadlineWarning;
import com.legal.government.entity.User;
import com.legal.government.service.AssetDeadlineWarningService;
import com.legal.government.util.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 涉案财物期限预警控制器
 * 权限说明：
 * - 案件管理部门(CASE_MANAGER)：管理全院财物预警
 * - 部门负责人(DEPT_HEAD)：管理本部门财物预警
 * - 承办人(CASE_HANDLER)：管理本人承办案件的财物预警
 * - 系统管理员(ADMIN)：拥有所有权限
 */
@RestController
@RequestMapping("/asset-deadline")
@CrossOrigin
public class AssetDeadlineWarningController {
    
    @Resource
    private AssetDeadlineWarningService warningService;

    @Resource
    private SecurityUtils securityUtils;
    
    /**
     * 获取预警列表（支持多条件筛选）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getWarningList(
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) String warningLevel,
            @RequestParam(required = false) String handleStatus,
            @RequestParam(required = false) String currentStage,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Map<String, Object> result = new HashMap<>();
        
        List<AssetDeadlineWarning> warnings;
        if (caseId != null) {
            warnings = warningService.getWarningsByCaseId(caseId);
        } else if (assetId != null) {
            warnings = warningService.getWarningsByAssetId(assetId);
        } else if (warningLevel != null) {
            warnings = warningService.getWarningsByLevel(warningLevel);
        } else if (handleStatus != null) {
            warnings = warningService.getWarningsByStatus(handleStatus);
        } else if (currentStage != null) {
            warnings = warningService.getStageStatistics().stream()
                    .filter(s -> currentStage.equals(s.get("current_stage")))
                    .findFirst()
                    .map(s -> warningService.getWarningsByCaseId((Long) s.get("caseId")))
                    .orElse(List.of());
        } else {
            // 获取所有预警（分页）
            warnings = warningService.list();
        }
        
        // 简单分页
        int total = warnings.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<AssetDeadlineWarning> pageData = start < total ? 
                warnings.subList(start, end) : List.of();
        
        result.put("list", pageData);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取预警详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<AssetDeadlineWarning> getWarningById(@PathVariable Long id) {
        AssetDeadlineWarning warning = warningService.getById(id);
        if (warning == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(warning);
    }
    
    /**
     * 创建预警记录
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<AssetDeadlineWarning> createWarning(
            @RequestBody AssetDeadlineWarning warning,
            HttpServletRequest request) {
        
        // 设置创建人
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null) {
            warning.setCreateUserId(currentUser.getId());
        }
        
        boolean success = warningService.createWarning(warning);
        if (success) {
            return ResponseEntity.ok(warning);
        }
        return ResponseEntity.badRequest().build();
    }
    
    /**
     * 更新预警记录
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Boolean> updateWarning(
            @PathVariable Long id,
            @RequestBody AssetDeadlineWarning warning) {
        
        warning.setId(id);
        boolean success = warningService.updateWarning(warning);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 处理预警（标记处理/完成/忽略）
     */
    @PostMapping("/{id}/handle")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Boolean> handleWarning(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        
        String action = (String) params.get("action");
        String remark = (String) params.get("remark");
        
        User currentUser = securityUtils.getCurrentUser(request);
        Long handlerId = currentUser != null ? currentUser.getId() : null;
        
        boolean success = warningService.handleWarning(id, action, handlerId, remark);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 批量处理预警
     */
    @PostMapping("/batch-handle")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','ADMIN')")
    public ResponseEntity<Boolean> batchHandleWarnings(
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        
        @SuppressWarnings("unchecked")
        List<Long> warningIds = (List<Long>) params.get("ids");
        String action = (String) params.get("action");
        String remark = (String) params.get("remark");
        
        User currentUser = securityUtils.getCurrentUser(request);
        Long handlerId = currentUser != null ? currentUser.getId() : null;
        
        for (Long warningId : warningIds) {
            warningService.handleWarning(warningId, action, handlerId, remark);
        }
        
        return ResponseEntity.ok(true);
    }
    
    /**
     * 获取预警统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = warningService.getWarningStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 获取各风险等级统计
     */
    @GetMapping("/statistics/level")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getLevelStatistics() {
        List<Map<String, Object>> stats = warningService.getLevelStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 获取各流程阶段统计
     */
    @GetMapping("/statistics/stage")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getStageStatistics() {
        List<Map<String, Object>> stats = warningService.getStageStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 获取即将到期的预警
     */
    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> getExpiringWarnings(
            @RequestParam(defaultValue = "7") Integer days) {
        
        List<AssetDeadlineWarning> warnings = warningService.getExpiringWarnings(days);
        return ResponseEntity.ok(warnings);
    }
    
    /**
     * 获取已超期的预警
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> getOverdueWarnings() {
        List<AssetDeadlineWarning> warnings = warningService.getOverdueWarnings();
        return ResponseEntity.ok(warnings);
    }
    
    /**
     * 获取待处理预警数量
     */
    @GetMapping("/pending-count")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Integer> getPendingCount() {
        int count = warningService.getPendingWarningsCount();
        return ResponseEntity.ok(count);
    }
    
    /**
     * 获取今日提醒列表
     */
    @GetMapping("/today-reminders")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> getTodayReminders() {
        List<AssetDeadlineWarning> reminders = warningService.getTodayReminders();
        return ResponseEntity.ok(reminders);
    }
    
    /**
     * 批量生成预警（扫描所有涉案财物）
     */
    @PostMapping("/generate-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> generateAllWarnings() {
        int count = warningService.batchGenerateWarnings();
        
        Map<String, Object> result = new HashMap<>();
        result.put("generatedCount", count);
        result.put("message", "成功生成" + count + "条预警记录");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 根据案件生成预警
     */
    @PostMapping("/generate/case/{caseId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> generateWarningsForCase(
            @PathVariable Long caseId) {
        
        List<AssetDeadlineWarning> warnings = warningService.generateWarningsForCase(caseId);
        return ResponseEntity.ok(warnings);
    }
    
    /**
     * 设置自定义提醒天数
     */
    @PutMapping("/asset/{assetId}/remind-days")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Boolean> setCustomRemindDays(
            @PathVariable Long assetId,
            @RequestBody Map<String, Integer> params) {
        
        Integer days = params.get("days");
        boolean success = warningService.setCustomRemindDays(assetId, days);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 删除预警记录
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','ADMIN')")
    public ResponseEntity<Boolean> deleteWarning(@PathVariable Long id) {
        boolean success = warningService.deleteWarning(id);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 获取案件财物预警概览
     */
    @GetMapping("/case/{caseId}/overview")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getCaseOverview(@PathVariable Long caseId) {
        Map<String, Object> overview = warningService.getCaseAssetWarningOverview(caseId);
        return ResponseEntity.ok(overview);
    }
    
    /**
     * 获取案件下特定阶段的预警
     */
    @GetMapping("/case/{caseId}/stage/{stage}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> getWarningsByStage(
            @PathVariable Long caseId,
            @PathVariable String stage) {
        
        List<AssetDeadlineWarning> warnings = warningService.getWarningsByCaseIdAndStage(caseId, stage);
        return ResponseEntity.ok(warnings);
    }
    
    /**
     * 获取下一步操作建议
     */
    @GetMapping("/suggestion")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getSuggestion(
            @RequestParam String currentStage,
            @RequestParam(required = false) String assetStatus) {
        
        String suggestion = warningService.getNextOperationSuggestion(currentStage, assetStatus);
        String legalBasis = "";
        
        Map<String, Object> result = new HashMap<>();
        result.put("suggestion", suggestion);
        result.put("legalBasis", legalBasis);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取法定时限天数配置
     */
    @GetMapping("/legal-deadline/{stage}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getLegalDeadline(
            @PathVariable String stage) {
        
        Integer days = warningService.getLegalDeadlineDays(stage);
        
        Map<String, Object> result = new HashMap<>();
        result.put("stage", stage);
        result.put("legalDeadlineDays", days);
        result.put("stageName", getStageName(stage));
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 导出预警数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','ADMIN')")
    public ResponseEntity<List<AssetDeadlineWarning>> exportWarnings(
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String handleStatus) {
        
        List<AssetDeadlineWarning> warnings;
        if (caseId != null) {
            warnings = warningService.getWarningsByCaseId(caseId);
        } else if (handleStatus != null) {
            warnings = warningService.getWarningsByStatus(handleStatus);
        } else {
            warnings = warningService.list();
        }
        
        return ResponseEntity.ok(warnings);
    }
    
    /**
     * 获取阶段中文名称
     */
    private String getStageName(String stage) {
        if (stage == null) return "未知";
        switch (stage) {
            case "SEIZURE": return "查封";
            case "DETAIN": return "扣押";
            case "FREEZE": return "冻结";
            case "FORFEIT": return "没收";
            case "RETURN": return "返还";
            case "DESTROY": return "销毁";
            default: return stage;
        }
    }
}
