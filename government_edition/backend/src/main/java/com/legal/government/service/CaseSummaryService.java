package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CaseSummary;

import java.util.Map;

/**
 * 案件AI智能总结评价服务
 * 提供案件结案时的智能分析、评价和总结功能
 */
public interface CaseSummaryService extends IService<CaseSummary> {

    /**
     * 为指定案件生成AI智能总结评价
     *
     * @param caseId 案件ID
     * @param handlerId 处理人ID（当前操作员）
     * @return 生成的案件总结
     */
    CaseSummary generateCaseSummary(Long caseId, Long handlerId);

    /**
     * 异步生成案件总结（用于大案件）
     *
     * @param caseId 案件ID
     * @param handlerId 处理人ID
     * @return 任务ID（用于查询进度）
     */
    String generateCaseSummaryAsync(Long caseId, Long handlerId);

    /**
     * 根据案件ID获取总结评价
     *
     * @param caseId 案件ID
     * @return 案件总结
     */
    CaseSummary getByCaseId(Long caseId);

    /**
     * 获取案件办理效率统计
     *
     * @param caseType 案件类型（可选）
     * @return 效率统计数据
     */
    Map<String, Object> getEfficiencyStatistics(String caseType);

    /**
     * 获取案件质量排行榜
     *
     * @param period 统计周期（month/quarter/year）
     * @param limit 返回数量
     * @return 排行榜数据
     */
    Map<String, Object> getQualityLeaderboard(String period, Integer limit);

    /**
     * 批量生成案件总结（结案批量处理）
     *
     * @param caseIdList 案件ID列表
     * @param handlerId 处理人ID
     * @return 生成结果统计
     */
    Map<String, Object> batchGenerateSummary(java.util.List<Long> caseIdList, Long handlerId);
}
