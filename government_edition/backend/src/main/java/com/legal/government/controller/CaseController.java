package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.CaseStage;
import com.legal.government.entity.User;
import com.legal.government.service.CaseFlowService;
import com.legal.government.util.SecurityUtils;
import org.springframework.http.ResponseEntity;
import com.legal.government.mapper.CaseInfoMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 案件管理控制器
 * 权限说明：
 * - 案件管理部门(CASE_MANAGER)：可查看全院案件
 * - 部门负责人(DEPT_HEAD)：可查看本部门案件
 * - 承办人(CASE_HANDLER)：仅可查看本人承办案件
 * - 系统管理员(ADMIN)：拥有所有权限
 */
@RestController
@RequestMapping("/case")
@CrossOrigin
public class CaseController {

    @Resource
    private CaseFlowService caseFlowService;

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private SecurityUtils securityUtils;

    /**
     * 分页查询案件列表
     * 案件管理部门：查看全院
     * 部门负责人：查看本部门
     * 承办人：查看本人
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getCaseList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String caseType,
            @RequestParam(required = false) String handlerName,
            @RequestParam(required = false) Long departmentId,
            HttpServletRequest request) {

        User currentUser = securityUtils.getCurrentUser(request);
        Page<CaseInfo> pageParam = new Page<>(page, pageSize);
        IPage<CaseInfo> result;

        // 根据角色决定数据范围
        if (currentUser != null) {
            switch (currentUser.getRole()) {
                case User.ROLE_CASE_MANAGER:
                case User.ROLE_ADMIN:
                    // 案件管理部门/管理员：可查看全院（不过滤）
                    break;
                case User.ROLE_DEPT_HEAD:
                    // 部门负责人：只看本部门，且不接收外部传入的 departmentId
                    departmentId = currentUser.getDepartmentId();
                    break;
                case User.ROLE_CASE_HANDLER:
                    // 承办人：只看本人承办
                    handlerName = currentUser.getRealName();
                    break;
            }
        }

        if (handlerName != null && !handlerName.isEmpty()) {
            result = caseFlowService.getCasesByHandlerName(pageParam, handlerName);
        } else if (departmentId != null) {
            result = caseFlowService.getCasesByDepartment(pageParam, departmentId);
        } else {
            if ("PENDING".equals(status)) {
                result = caseFlowService.getPendingCases(pageParam, null, departmentId);
            } else if ("CLOSED".equals(status)) {
                result = caseFlowService.getClosedCases(pageParam, null, departmentId);
            } else {
                result = caseFlowService.getInProgressCases(pageParam, null, departmentId);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取案件详情
     * 所有角色均可查看（需在方法内做数据权限校验）
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<CaseInfo> getCaseById(@PathVariable Long id, HttpServletRequest request) {
        CaseInfo caseInfo = caseInfoMapper.selectById(id);
        if (caseInfo == null) {
            return ResponseEntity.notFound().build();
        }

        // 数据权限校验
        if (!hasViewPermission(caseInfo, request)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(caseInfo);
    }

    /**
     * 创建案件
     * 案件管理部门和部门负责人可创建
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','ADMIN')")
    public ResponseEntity<CaseInfo> createCase(@RequestBody CaseInfo caseInfo, HttpServletRequest request) {
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser != null && User.ROLE_DEPT_HEAD.equals(currentUser.getRole())) {
            // 部门负责人创建的案件自动归属本部门
            caseInfo.setDepartmentId(currentUser.getDepartmentId());
            caseInfo.setDepartmentName(currentUser.getDepartment());
        }

        caseInfo.setStatus(CaseInfo.STATUS_PENDING);
        caseInfo.setCreateTime(java.time.LocalDateTime.now());
        caseInfo.setUpdateTime(java.time.LocalDateTime.now());
        caseFlowService.save(caseInfo);

        // 初始化案件阶段
        caseFlowService.initializeCaseStages(caseInfo);

        return ResponseEntity.ok(caseInfo);
    }

    /**
     * 更新案件
     * 案件管理部门可更新任意案件
     * 部门负责人可更新本部门案件
     * 承办人可更新本人承办案件
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Boolean> updateCase(@PathVariable Long id, @RequestBody CaseInfo caseInfo, HttpServletRequest request) {
        CaseInfo existingCase = caseInfoMapper.selectById(id);
        if (existingCase == null) {
            return ResponseEntity.notFound().build();
        }

        // 数据权限校验
        if (!hasUpdatePermission(existingCase, request)) {
            return ResponseEntity.status(403).build();
        }

        caseInfo.setId(id);
        caseInfo.setUpdateTime(java.time.LocalDateTime.now());
        boolean success = caseFlowService.updateById(caseInfo);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除案件
     * 仅案件管理部门和系统管理员可删除
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','ADMIN')")
    public ResponseEntity<Boolean> deleteCase(@PathVariable Long id) {
        boolean success = caseFlowService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取案件的所有阶段
     */
    @GetMapping("/{id}/stages")
    public ResponseEntity<List<CaseStage>> getCaseStages(@PathVariable Long id) {
        List<CaseStage> stages = caseFlowService.getStagesByCaseId(id);
        return ResponseEntity.ok(stages);
    }

    /**
     * 获取案件的当前阶段
     */
    @GetMapping("/{id}/current-stage")
    public ResponseEntity<CaseStage> getCurrentStage(@PathVariable Long id) {
        CaseStage stage = caseFlowService.getCurrentStage(id);
        if (stage == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(stage);
    }

    /**
     * 更新案件阶段
     */
    @PutMapping("/{id}/stage")
    public ResponseEntity<Boolean> updateCaseStage(
            @PathVariable Long id,
            @RequestParam String stageCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String remark) {

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        boolean success = caseFlowService.updateCaseStage(id, stageCode, start, remark);
        return ResponseEntity.ok(success);
    }

    /**
     * 推进案件到下一阶段
     */
    @PostMapping("/{id}/advance-stage")
    public ResponseEntity<Boolean> advanceStage(@PathVariable Long id, @RequestParam(required = false) String remark) {
        boolean success = caseFlowService.advanceToNextStage(id, remark);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取案件期限概览
     */
    @GetMapping("/{id}/deadlines")
    public ResponseEntity<Map<String, Object>> getCaseDeadlines(@PathVariable Long id) {
        Map<String, Object> overview = caseFlowService.getCaseDeadlineOverview(id);
        return ResponseEntity.ok(overview);
    }

    /**
     * 获取案件进度百分比
     */
    @GetMapping("/{id}/progress")
    public ResponseEntity<Map<String, Object>> getCaseProgress(@PathVariable Long id) {
        Integer progress = caseFlowService.getCaseProgressPercentage(id);
        Map<String, Object> result = new HashMap<>();
        result.put("progress", progress);
        result.put("caseId", id);
        return ResponseEntity.ok(result);
    }

    /**
     * 结案
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<Boolean> closeCase(@PathVariable Long id) {
        boolean success = caseFlowService.advanceToNextStage(id, "案件结案");
        return ResponseEntity.ok(success);
    }

    /**
     * 归档
     */
    @PostMapping("/{id}/archive")
    public ResponseEntity<Boolean> archiveCase(@PathVariable Long id) {
        boolean success = caseFlowService.batchUpdateCaseStatus(List.of(id), CaseInfo.STATUS_ARCHIVED);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取个人待办案件（进行中）
     */
    @GetMapping("/my/pending")
    public ResponseEntity<Map<String, Object>> getMyPendingCases(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId) {

        Page<CaseInfo> pageParam = new Page<>(page, pageSize);
        IPage<CaseInfo> result = caseFlowService.getInProgressCases(pageParam, userId, null);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取个人已结案案件
     */
    @GetMapping("/my/closed")
    public ResponseEntity<Map<String, Object>> getMyClosedCases(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId) {

        Page<CaseInfo> pageParam = new Page<>(page, pageSize);
        IPage<CaseInfo> result = caseFlowService.getClosedCases(pageParam, userId, null);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());

        return ResponseEntity.ok(response);
    }

    /**
     * 根据承办人姓名查询案件
     */
    @GetMapping("/search/handler")
    public ResponseEntity<Map<String, Object>> searchByHandler(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String handlerName) {

        Page<CaseInfo> pageParam = new Page<>(page, pageSize);
        IPage<CaseInfo> result = caseFlowService.getCasesByHandlerName(pageParam, handlerName);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("handlerName", handlerName);

        return ResponseEntity.ok(response);
    }

    /**
     * 获取部门案件列表
     */
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<Map<String, Object>> getDepartmentCases(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @PathVariable Long departmentId,
            @RequestParam(required = false) String status) {

        Page<CaseInfo> pageParam = new Page<>(page, pageSize);
        IPage<CaseInfo> result = caseFlowService.getCasesByDepartment(pageParam, departmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("departmentId", departmentId);

        return ResponseEntity.ok(response);
    }

    /**
     * 获取案件统计信息
     * 案件管理部门：全院统计
     * 部门负责人：本部门统计
     * 承办人：个人统计
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long departmentId,
            HttpServletRequest request) {

        User currentUser = securityUtils.getCurrentUser(request);

        // 根据角色决定数据范围
        if (currentUser != null) {
            switch (currentUser.getRole()) {
                case User.ROLE_CASE_MANAGER:
                case User.ROLE_ADMIN:
                    // 案件管理部门/管理员：全院统计
                    break;
                case User.ROLE_DEPT_HEAD:
                    // 部门负责人：本部门统计
                    departmentId = currentUser.getDepartmentId();
                    break;
                case User.ROLE_CASE_HANDLER:
                    // 承办人：个人统计（返回null，让前端调用个人统计接口）
                    departmentId = null;
                    break;
            }
        }

        Map<String, Object> stats = caseFlowService.getCaseStatistics(departmentId);

        // 如果是承办人，添加个人统计信息
        if (currentUser != null && User.ROLE_CASE_HANDLER.equals(currentUser.getRole())) {
            Map<String, Object> personalStats = caseFlowService.getCaseStatistics(null);
            stats.put("personal", personalStats);
            stats.put("userId", currentUser.getId());
            stats.put("userName", currentUser.getRealName());
        }

        return ResponseEntity.ok(stats);
    }

    /**
     * 获取个人案件统计
     */
    @GetMapping("/my/statistics")
    @PreAuthorize("hasAnyRole('CASE_MANAGER','DEPT_HEAD','CASE_HANDLER','ADMIN')")
    public ResponseEntity<Map<String, Object>> getMyStatistics(HttpServletRequest request) {
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }

        Map<String, Object> stats = caseFlowService.getCaseStatistics(null);
        stats.put("userId", currentUser.getId());
        stats.put("userName", currentUser.getRealName());
        stats.put("role", currentUser.getRole());
        stats.put("departmentId", currentUser.getDepartmentId());
        stats.put("departmentName", currentUser.getDepartment());

        return ResponseEntity.ok(stats);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查查看权限
     */
    private boolean hasViewPermission(CaseInfo caseInfo, HttpServletRequest request) {
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser == null) {
            return false;
        }

        switch (currentUser.getRole()) {
            case User.ROLE_ADMIN:
            case User.ROLE_CASE_MANAGER:
                // 管理员和案件管理部门可以查看所有
                return true;
            case User.ROLE_DEPT_HEAD:
                // 部门负责人只能查看本部门案件
                return currentUser.getDepartmentId() != null &&
                       currentUser.getDepartmentId().equals(caseInfo.getDepartmentId());
            case User.ROLE_CASE_HANDLER:
                // 承办人只能查看自己承办的案件
                return currentUser.getId() != null &&
                       currentUser.getId().equals(caseInfo.getHandlerId());
            default:
                return false;
        }
    }

    /**
     * 检查更新权限
     */
    private boolean hasUpdatePermission(CaseInfo caseInfo, HttpServletRequest request) {
        User currentUser = securityUtils.getCurrentUser(request);
        if (currentUser == null) {
            return false;
        }

        switch (currentUser.getRole()) {
            case User.ROLE_ADMIN:
            case User.ROLE_CASE_MANAGER:
                // 管理员和案件管理部门可以更新所有
                return true;
            case User.ROLE_DEPT_HEAD:
                // 部门负责人只能更新本部门案件
                return currentUser.getDepartmentId() != null &&
                       currentUser.getDepartmentId().equals(caseInfo.getDepartmentId());
            case User.ROLE_CASE_HANDLER:
                // 承办人只能更新自己承办的案件
                return currentUser.getId() != null &&
                       currentUser.getId().equals(caseInfo.getHandlerId());
            default:
                return false;
        }
    }
}
