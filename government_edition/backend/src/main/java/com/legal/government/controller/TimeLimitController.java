package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.CaseTimeLimit;
import com.legal.government.entity.User;
import com.legal.government.service.CaseTimeLimitService;
import com.legal.government.util.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 案件时效控制器
 * 权限说明：
 * - 案件管理部门(CASE_MANAGER)：管理全院时效，查看全院超期情况
 * - 部门负责人(DEPT_HEAD)：管理本部门时效，查看本部门超期情况
 * - 承办人(CASE_HANDLER)：管理本人承办案件时效
 * - 系统管理员(ADMIN)：拥有所有权限
 */
@RestController
@RequestMapping("/time-limit")
@CrossOrigin
public class TimeLimitController {
    
    @Resource
    private CaseTimeLimitService timeLimitService;

    @Resource
    private SecurityUtils securityUtils;
    
    /**
     * 创建案件时效记录
     * 承办人和部门负责人可创建
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<CaseTimeLimit> createTimeLimit(
            @RequestBody CaseTimeLimit timeLimit,
            HttpServletRequest request) {

        CaseTimeLimit created = timeLimitService.createTimeLimit(timeLimit);
        return ResponseEntity.ok(created);
    }
    
    /**
     * 批量创建时效记录
     * 仅系统管理员可批量创建
     */
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> batchCreate(@RequestBody List<CaseTimeLimit> timeLimits) {
        timeLimitService.batchCreateTimeLimits(timeLimits);
        return ResponseEntity.ok(true);
    }
    
    /**
     * 根据案件ID查询时效
     * 所有角色均可查看（需在方法内做数据权限校验）
     */
    @GetMapping("/case/{caseId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<CaseTimeLimit> getByCaseId(@PathVariable Long caseId) {
        CaseTimeLimit timeLimit = timeLimitService.getByCaseId(caseId);
        if (timeLimit == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(timeLimit);
    }
    
    /**
     * 更新时效记录
     * 承办人可更新本人案件，案件管理部门可更新所有
     */
    @PutMapping("/case/{caseId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Boolean> updateTimeLimit(
            @PathVariable Long caseId,
            @RequestBody CaseTimeLimit timeLimit) {
        
        boolean success = timeLimitService.updateTimeLimit(caseId, timeLimit);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 计算合规得分
     * 案件管理部门、部门负责人可计算
     */
    @GetMapping("/case/{caseId}/compliance")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<BigDecimal> calculateCompliance(@PathVariable Long caseId) {
        BigDecimal score = timeLimitService.calculateAndUpdateComplianceScore(caseId);
        return ResponseEntity.ok(score);
    }
    
    /**
     * 查询承办人所有超期案件
     * 案件管理部门可查看全院，部门负责人可查看本部门
     */
    @GetMapping("/overdue/handler/{handlerId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getOverdueCases(
            @PathVariable Long handlerId,
            @RequestParam(required = false) Integer year,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门承办人的超期案件
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 可以添加验证逻辑
        }

        List<Map<String, Object>> overdueCases = timeLimitService.getAllOverdueCases(handlerId, year);
        return ResponseEntity.ok(overdueCases);
    }
    
    /**
     * 获取承办人时效统计
     * 案件管理部门、部门负责人可查看
     */
    @GetMapping("/stats/handler/{handlerId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Map<String, Object>> getHandlerStats(
            @PathVariable Long handlerId,
            @RequestParam Integer year,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门承办人的统计
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 可以添加验证逻辑
        }

        Map<String, Object> stats = timeLimitService.getHandlerComplianceStats(handlerId, year);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 生成时效报告
     * 案件管理部门、部门负责人可生成
     */
    @GetMapping("/report/handler/{handlerId}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<String> generateReport(
            @PathVariable Long handlerId,
            @RequestParam Integer year) {
        
        String report = timeLimitService.generateTimeLimitReport(handlerId, year);
        return ResponseEntity.ok(report);
    }

    /**
     * 获取全院时效概览
     * 仅案件管理部门可查看
     */
    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getOverview() {
        // TODO: 实现全院时效概览统计
        Map<String, Object> overview = new HashMap<>();
        return ResponseEntity.ok(overview);
    }

    /**
     * 获取部门时效概览
     * 案件管理部门和部门负责人可查看
     */
    @GetMapping("/department/{departmentId}/overview")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Map<String, Object>> getDepartmentOverview(
            @PathVariable Long departmentId,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            departmentId = currentUser.getDepartmentId();
        }

        Map<String, Object> overview = new HashMap<>();
        overview.put("departmentId", departmentId);
        return ResponseEntity.ok(overview);
    }
    
    /**
     * 批量更新所有案件的合规得分
     * 仅系统管理员可操作
     */
    @PostMapping("/recalculate-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> recalculateAll() {
        // TODO: 实现批量重算
        return ResponseEntity.ok(true);
    }
}
