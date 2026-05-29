package com.legal.government.service;

import com.legal.government.entity.AssessmentDetail;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 考核明细服务接口
 */
public interface AssessmentDetailService {
    
    /**
     * 根据考核ID查询考核明细
     */
    List<AssessmentDetail> getDetailsByAssessmentId(Long assessmentId);
    
    /**
     * 创建考核明细
     */
    AssessmentDetail createDetail(AssessmentDetail detail);
    
    /**
     * 批量创建考核明细
     */
    void batchCreateDetails(List<AssessmentDetail> details);
    
    /**
     * 更新单个案件得分
     */
    boolean updateCaseScore(Long detailId, BigDecimal timeLimitScore, 
                           BigDecimal documentScore, BigDecimal processScore, BigDecimal archiveScore);
    
    /**
     * 重新计算所有案件得分
     */
    void recalculateScores(Long assessmentId);
    
    /**
     * 查询超期案件列表
     */
    List<AssessmentDetail> getOverdueCases(Long assessmentId);
    
    /**
     * 查询归档超期案件
     */
    List<AssessmentDetail> getArchiveOverdueCases(Long assessmentId);
    
    /**
     * 获取案件得分详情
     */
    AssessmentDetail getCaseDetail(Long assessmentId, Long caseId);
    
    /**
     * 统计考核明细汇总
     */
    Map<String, Object> calculateSummary(Long assessmentId);
}
