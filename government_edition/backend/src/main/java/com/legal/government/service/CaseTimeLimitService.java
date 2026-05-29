package com.legal.government.service;

import com.legal.government.entity.CaseTimeLimit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 案件时效服务接口
 */
public interface CaseTimeLimitService {

    /**
     * 创建案件时效记录
     */
    CaseTimeLimit createTimeLimit(CaseTimeLimit timeLimit);

    /**
     * 批量创建时效记录
     */
    void batchCreateTimeLimits(List<CaseTimeLimit> timeLimits);

    /**
     * 根据案件ID查询时效
     */
    CaseTimeLimit getByCaseId(Long caseId);

    /**
     * 更新时效记录
     */
    boolean updateTimeLimit(Long caseId, CaseTimeLimit timeLimit);

    /**
     * 计算并更新合规得分
     */
    BigDecimal calculateAndUpdateComplianceScore(Long caseId);

    /**
     * 统计承办人时效合规情况
     */
    Map<String, Object> getHandlerComplianceStats(Long handlerId, Integer year);

    /**
     * 查询所有超期案件
     */
    List<Map<String, Object>> getAllOverdueCases(Long handlerId, Integer year);

    /**
     * 生成时效报告
     */
    String generateTimeLimitReport(Long handlerId, Integer year);
}
