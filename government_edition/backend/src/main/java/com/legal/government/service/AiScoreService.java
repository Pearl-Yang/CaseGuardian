package com.legal.government.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.AiScoreRecord;
import com.legal.government.entity.AiScoreDetail;
import com.legal.government.entity.AiScoreConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI评分服务接口
 */
public interface AiScoreService extends IService<AiScoreRecord> {

    /**
     * 创建评分记录
     */
    AiScoreRecord createScoreRecord(AiScoreRecord record);

    /**
     * 根据案件ID获取评分记录
     */
    AiScoreRecord getByCaseId(Long caseId);

    /**
     * 获取评分记录详情（包含明细）
     */
    Map<String, Object> getScoreRecordDetail(Long id);

    /**
     * 分页查询评分记录
     */
    IPage<AiScoreRecord> getPageList(Page<AiScoreRecord> page, Map<String, Object> conditions);

    /**
     * 获取最近评分记录
     */
    List<AiScoreRecord> getRecentRecords(Integer limit);

    /**
     * 执行AI评分（计算三个维度）
     */
    AiScoreRecord performAiScoring(Long caseId, Map<String, Object> scoringConfig);

    /**
     * 计算综合评分
     */
    BigDecimal calculateTotalScore(BigDecimal entityScore, BigDecimal procedureScore, BigDecimal documentScore,
                                   BigDecimal entityWeight, BigDecimal procedureWeight, BigDecimal documentWeight);

    /**
     * 确定评分等级
     */
    Map<String, String> determineScoreLevel(BigDecimal totalScore);

    /**
     * 获取评分配置
     */
    List<AiScoreConfig> getScoringConfig();

    /**
     * 获取评分明细
     */
    List<AiScoreDetail> getScoreDetails(Long scoreRecordId);

    /**
     * 获取评分明细（按维度）
     */
    List<AiScoreDetail> getScoreDetailsByDimension(Long scoreRecordId, String dimension);

    /**
     * 获取评分统计（部门维度）
     */
    Map<String, Object> getDepartmentStatistics();

    /**
     * 获取评分统计（承办人维度）
     */
    List<Map<String, Object>> getHandlerStatistics();

    /**
     * 获取评分趋势
     */
    List<Map<String, Object>> getScoreTrend();

    /**
     * 提交审核
     */
    boolean submitForReview(Long id, Long reviewerId, String reviewerName);

    /**
     * 审核评分记录
     */
    boolean reviewScoreRecord(Long id, String reviewStatus, String reviewRemark);

    /**
     * 获取评分计算过程
     */
    Map<String, Object> getCalculationProcess(Long id);

    /**
     * 获取评分实例
     */
    List<AiScoreRecord> getScoreExamples();

    /**
     * 获取维度评分详情
     */
    Map<String, Object> getDimensionDetail(Long id, String dimension);

    /**
     * 批量审核
     */
    boolean batchReview(List<Long> ids, String reviewStatus);

    /**
     * 删除评分记录
     */
    boolean deleteScoreRecord(Long id);

    /**
     * 导出评分报告
     */
    Map<String, Object> exportScoreReport(Long id);
}
