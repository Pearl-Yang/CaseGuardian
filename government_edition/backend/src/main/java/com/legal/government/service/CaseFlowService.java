package com.legal.government.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.CaseStage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 案件流程管理服务接口
 * 负责案件流程的阶段管理、时间期限跟踪
 */
public interface CaseFlowService extends IService<CaseInfo> {

    /**
     * 根据案件ID获取所有阶段
     */
    List<CaseStage> getStagesByCaseId(Long caseId);

    /**
     * 根据案件ID和阶段代码获取阶段
     */
    CaseStage getStageByCaseIdAndCode(Long caseId, String stageCode);

    /**
     * 根据案件ID获取当前阶段
     */
    CaseStage getCurrentStage(Long caseId);

    /**
     * 更新案件阶段
     */
    boolean updateCaseStage(Long caseId, String stageCode, LocalDate startDate, String remark);

    /**
     * 开始下一阶段
     */
    boolean advanceToNextStage(Long caseId, String remark);

    /**
     * 初始化案件阶段（创建阶段计划）
     */
    boolean initializeCaseStages(CaseInfo caseInfo);

    /**
     * 获取案件的期限概览
     */
    Map<String, Object> getCaseDeadlineOverview(Long caseId);

    /**
     * 获取案件进度百分比
     */
    Integer getCaseProgressPercentage(Long caseId);

    /**
     * 批量更新案件阶段（用于结案）
     */
    boolean batchUpdateCaseStatus(List<Long> caseIds, String newStatus);

    /**
     * 查询待办案件列表
     */
    IPage<CaseInfo> getPendingCases(Page<CaseInfo> page, Long handlerId, Long departmentId);

    /**
     * 查询进行中的案件
     */
    IPage<CaseInfo> getInProgressCases(Page<CaseInfo> page, Long handlerId, Long departmentId);

    /**
     * 查询已结案案件
     */
    IPage<CaseInfo> getClosedCases(Page<CaseInfo> page, Long handlerId, Long departmentId);

    /**
     * 根据承办人姓名查询案件
     */
    IPage<CaseInfo> getCasesByHandlerName(Page<CaseInfo> page, String handlerName);

    /**
     * 根据部门查询案件
     */
    IPage<CaseInfo> getCasesByDepartment(Page<CaseInfo> page, Long departmentId);

    /**
     * 获取案件统计信息
     */
    Map<String, Object> getCaseStatistics(Long departmentId);
}
