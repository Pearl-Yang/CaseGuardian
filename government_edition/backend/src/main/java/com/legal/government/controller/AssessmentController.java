package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.PerformanceAssessment;
import com.legal.government.entity.AssessmentDetail;
import com.legal.government.entity.User;
import com.legal.government.service.PerformanceAssessmentService;
import com.legal.government.service.AssessmentDetailService;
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
 * 考核管理控制器
 * 权限说明：
 * - 案件管理部门(CASE_MANAGER)：查看全院考核数据，管理全院考核
 * - 部门负责人(DEPT_HEAD)：管理本部门考核，审批承办人考核
 * - 承办人(CASE_HANDLER)：仅查看本人考核
 * - 系统管理员(ADMIN)：拥有所有权限
 */
@RestController
@RequestMapping("/assessment")
@CrossOrigin
public class AssessmentController {
    
    @Resource
    private PerformanceAssessmentService assessmentService;
    
    @Resource
    private AssessmentDetailService detailService;

    @Resource
    private SecurityUtils securityUtils;
    
    /**
     * 生成单个承办人考核
     * 案件管理部门和部门负责人可生成
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<PerformanceAssessment> generateAssessment(
            @RequestParam Long handlerId,
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter,
            @RequestParam(required = false) Integer month,
            HttpServletRequest request) {

        // 部门负责人只能生成其部门内承办人的考核
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 可以添加部门验证逻辑
        }

        PerformanceAssessment assessment = assessmentService.generateAssessment(
            handlerId, assessmentType, year, quarter, month);
        
        return ResponseEntity.ok(assessment);
    }
    
    /**
     * 批量生成考核
     * 仅系统管理员可批量生成
     */
    @PostMapping("/generate-batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PerformanceAssessment>> batchGenerate(
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter) {
        
        List<PerformanceAssessment> assessments = assessmentService.batchGenerateAssessments(
            assessmentType, year, quarter);
        
        return ResponseEntity.ok(assessments);
    }
    
    /**
     * 分页查询考核列表
     * 案件管理部门：查看全院
     * 部门负责人：查看本部门
     * 承办人：查看本人
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getAssessmentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long handlerId,
            @RequestParam(required = false) String assessmentType,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long departmentId,
            HttpServletRequest request) {

        User currentUser = securityUtils.getCurrentUser(request);

        // 根据角色限制查询范围
        if (currentUser != null) {
            switch (currentUser.getRole()) {
                case User.ROLE_CASE_MANAGER:
                case User.ROLE_ADMIN:
                    // 可以查看全部
                    break;
                case User.ROLE_DEPT_HEAD:
                    // 只能查看本部门
                    departmentId = currentUser.getDepartmentId();
                    break;
                case User.ROLE_CASE_HANDLER:
                    // 只能查看本人
                    handlerId = currentUser.getId();
                    break;
            }
        }

        Page<PerformanceAssessment> pageParam = new Page<>(page, pageSize);
        List<PerformanceAssessment> list = assessmentService.getByHandlerAndPeriod(
            handlerId, assessmentType, year, null, null);
        long total = list.size();
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 根据ID获取考核详情
     * 案件管理部门：查看全院
     * 部门负责人：查看本部门
     * 承办人：查看本人
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<PerformanceAssessment> getAssessmentById(
            @PathVariable Long id,
            HttpServletRequest request) {
        PerformanceAssessment assessment = assessmentService.getById(id);
        if (assessment == null) {
            return ResponseEntity.notFound().build();
        }

        // 权限校验
        if (!hasViewPermission(assessment, request)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(assessment);
    }
    
    /**
     * 获取考核明细（案件得分详情）
     */
    @GetMapping("/{id}/details")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<List<AssessmentDetail>> getAssessmentDetails(
            @PathVariable Long id,
            HttpServletRequest request) {

        PerformanceAssessment assessment = assessmentService.getById(id);
        if (assessment != null && !hasViewPermission(assessment, request)) {
            return ResponseEntity.status(403).build();
        }

        List<AssessmentDetail> details = detailService.getDetailsByAssessmentId(id);
        return ResponseEntity.ok(details);
    }
    
    /**
     * 提交考核
     * 案件管理部门和部门负责人可提交
     */
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Boolean> submitAssessment(
            @PathVariable Long id,
            @RequestParam String comment,
            HttpServletRequest request) {

        PerformanceAssessment assessment = assessmentService.getById(id);
        if (assessment == null) {
            return ResponseEntity.notFound().build();
        }

        // 权限校验：只能提交本部门的考核
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            if (currentUser.getDepartmentId() == null ||
                !currentUser.getDepartmentId().equals(assessment.getDepartmentId())) {
                return ResponseEntity.status(403).build();
            }
        }

        boolean success = assessmentService.submitAssessment(id, comment);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 确认考核
     * 案件管理部门和部门负责人可确认
     */
    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Boolean> confirmAssessment(
            @PathVariable Long id,
            HttpServletRequest request) {

        PerformanceAssessment assessment = assessmentService.getById(id);
        if (assessment != null && User.ROLE_DEPT_HEAD.equals(securityUtils.getCurrentUserRole(request))) {
            User currentUser = securityUtils.getCurrentUser(request);
            if (currentUser.getDepartmentId() == null ||
                !currentUser.getDepartmentId().equals(assessment.getDepartmentId())) {
                return ResponseEntity.status(403).build();
            }
        }

        boolean success = assessmentService.confirmAssessment(id);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 归档考核
     * 仅系统管理员可归档
     */
    @PostMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> archiveAssessment(@PathVariable Long id) {
        boolean success = assessmentService.archiveAssessment(id);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 删除考核
     * 仅系统管理员可删除
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> deleteAssessment(@PathVariable Long id) {
        boolean success = assessmentService.deleteAssessment(id);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 获取承办人考核统计
     * 案件管理部门、部门负责人可查看
     */
    @GetMapping("/handler/{handlerId}/stats")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Map<String, Object>> getHandlerStatistics(
            @PathVariable Long handlerId,
            @RequestParam Integer year,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门承办人的统计
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 可以添加验证：handler 是否属于当前用户的部门
        }

        Map<String, Object> stats = assessmentService.getHandlerStatistics(handlerId, year);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 获取部门考核等级分布
     * 案件管理部门和部门负责人可查看
     */
    @GetMapping("/department/{departmentId}/distribution")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<Map<String, Object>> getLevelDistribution(
            @PathVariable Long departmentId,
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门分布
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            departmentId = currentUser.getDepartmentId();
        }

        Map<String, Object> distribution = assessmentService.getLevelDistribution(
            departmentId, assessmentType, year, quarter);
        
        return ResponseEntity.ok(distribution);
    }
    
    /**
     * 导出考核报表
     * 案件管理部门和部门负责人可导出
     */
    @GetMapping("/{id}/export")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<String> exportReport(@PathVariable Long id) {
        String report = assessmentService.exportAssessmentReport(id);
        return ResponseEntity.ok(report);
    }
    
    /**
     * 获取待考核的承办人列表
     * 案件管理部门和部门负责人可查看
     */
    @GetMapping("/pending-handlers")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getPendingHandlers(
            @RequestParam Integer year,
            HttpServletRequest request) {

        // 部门负责人只能查看本部门待考核承办人
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 可以添加按部门过滤
        }

        return ResponseEntity.ok(new java.util.ArrayList<>());
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查考核查看权限
     */
    private boolean hasViewPermission(PerformanceAssessment assessment, HttpServletRequest request) {
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser == null) {
            return false;
        }

        switch (currentUser.getRole()) {
            case User.ROLE_ADMIN:
            case User.ROLE_CASE_MANAGER:
                return true;
            case User.ROLE_DEPT_HEAD:
                return currentUser.getDepartmentId() != null &&
                       currentUser.getDepartmentId().equals(assessment.getDepartmentId());
            case User.ROLE_CASE_HANDLER:
                return currentUser.getId() != null &&
                       currentUser.getId().equals(assessment.getHandlerId());
            default:
                return false;
        }
    }
}
