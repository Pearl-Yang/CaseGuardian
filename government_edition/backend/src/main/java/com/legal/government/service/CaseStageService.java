package com.legal.government.service;

import com.legal.government.entity.CaseStage;
import java.util.List;

/**
 * 案件阶段服务接口
 * 用于个案全景地图
 */
public interface CaseStageService {

    /**
     * 根据案件ID获取所有阶段（按顺序）
     */
    List<CaseStage> getStagesByCaseId(Long caseId);

    /**
     * 初始化案件阶段（创建阶段记录）
     */
    void initCaseStages(Long caseId, String caseType);

    /**
     * 更新阶段状态
     */
    void updateStageStatus(Long stageId, String status);

    /**
     * 处理阶段自查
     */
    CaseStage selfCheck(Long stageId, Long checkerId, String notes);

    /**
     * 标记阶段完成
     */
    void completeStage(Long stageId);

    /**
     * 获取当前进行中的阶段
     */
    CaseStage getCurrentStage(Long caseId);

    /**
     * 获取有预警的案件
     */
    List<CaseStage> getWarningStages();

    /**
     * 获取案件阶段统计数据
     */
    List<CaseStage> getStageStatistics(Long caseId);
}
