package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.AssetDeadlineWarning;
import com.legal.government.entity.CaseAsset;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 涉案财物期限预警服务接口
 */
public interface AssetDeadlineWarningService extends IService<AssetDeadlineWarning> {
    
    /**
     * 根据案件ID获取预警列表
     */
    List<AssetDeadlineWarning> getWarningsByCaseId(Long caseId);
    
    /**
     * 根据财物ID获取预警列表
     */
    List<AssetDeadlineWarning> getWarningsByAssetId(Long assetId);
    
    /**
     * 获取即将到期的预警
     */
    List<AssetDeadlineWarning> getExpiringWarnings(Integer daysBefore);
    
    /**
     * 获取已超期的预警
     */
    List<AssetDeadlineWarning> getOverdueWarnings();
    
    /**
     * 根据预警级别获取预警列表
     */
    List<AssetDeadlineWarning> getWarningsByLevel(String level);
    
    /**
     * 根据处理状态获取预警列表
     */
    List<AssetDeadlineWarning> getWarningsByStatus(String status);
    
    /**
     * 获取预警统计信息
     */
    Map<String, Object> getWarningStatistics();
    
    /**
     * 获取各风险等级统计
     */
    List<Map<String, Object>> getLevelStatistics();
    
    /**
     * 获取各流程阶段统计
     */
    List<Map<String, Object>> getStageStatistics();
    
    /**
     * 创建预警记录
     */
    boolean createWarning(AssetDeadlineWarning warning);
    
    /**
     * 更新预警记录
     */
    boolean updateWarning(AssetDeadlineWarning warning);
    
    /**
     * 处理预警（标记处理/忽略）
     */
    boolean handleWarning(Long warningId, String action, Long handlerId, String remark);
    
    /**
     * 根据涉案财物自动生成预警
     */
    List<AssetDeadlineWarning> generateWarningsForAsset(CaseAsset asset);
    
    /**
     * 批量生成预警（扫描所有涉案财物）
     */
    int batchGenerateWarnings();
    
    /**
     * 根据案件生成预警
     */
    List<AssetDeadlineWarning> generateWarningsForCase(Long caseId);
    
    /**
     * 获取待处理预警总数
     */
    int getPendingWarningsCount();
    
    /**
     * 获取今日提醒列表
     */
    List<AssetDeadlineWarning> getTodayReminders();
    
    /**
     * 设置自定义提醒天数
     */
    boolean setCustomRemindDays(Long assetId, Integer days);
    
    /**
     * 根据创建人查询预警
     */
    List<AssetDeadlineWarning> getWarningsByUserId(Long userId);
    
    /**
     * 删除预警记录
     */
    boolean deleteWarning(Long warningId);
    
    /**
     * 获取案件下特定阶段的预警
     */
    List<AssetDeadlineWarning> getWarningsByCaseIdAndStage(Long caseId, String stage);
    
    /**
     * 更新预警状态
     */
    boolean updateWarningStatus(Long warningId, String status);
    
    /**
     * 根据财物状态获取下一步操作建议
     */
    String getNextOperationSuggestion(String currentStage, String assetStatus);
    
    /**
     * 获取阶段对应的法定时限天数
     */
    Integer getLegalDeadlineDays(String stage);
    
    /**
     * 获取某案件的所有财物预警概览
     */
    Map<String, Object> getCaseAssetWarningOverview(Long caseId);
}
