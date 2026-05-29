package com.legal.government.service;

import com.legal.government.entity.CardFillRecord;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 案卡自动回填服务接口
 */
public interface CardFillService {

    /**
     * 执行自动回填（异步）
     *
     * @param caseId 案件ID
     * @param documentId 文书ID
     * @return 回填记录ID
     */
    CompletableFuture<Long> autoFillAsync(String caseId, Long documentId);

    /**
     * 执行自动回填（同步）
     *
     * @param caseId 案件ID
     * @param documentId 文书ID
     * @return 回填记录
     */
    CardFillRecord autoFill(String caseId, Long documentId);

    /**
     * 批量回填（案件多份文书）
     *
     * @param caseId 案件ID
     * @param documentIds 文书ID列表
     * @return 回填记录列表
     */
    java.util.List<CardFillRecord> batchFill(String caseId, java.util.List<Long> documentIds);

    /**
     * 获取回填结果
     *
     * @param recordId 回填记录ID
     * @return 回填记录
     */
    CardFillRecord getFillResult(Long recordId);

    /**
     * 获取案件的最新回填记录
     *
     * @param caseId 案件ID
     * @return 回填记录
     */
    CardFillRecord getLatestFillRecord(String caseId);

    /**
     * 获取案件回填历史（版本对比）
     *
     * @param caseId 案件ID
     * @return 版本历史列表
     */
    java.util.List<CardFillRecord> getFillHistory(String caseId);

    /**
     * 人工确认回填
     *
     * @param recordId 回填记录ID
     * @param reviewer 审核人
     * @param corrections 修正数据
     * @param comment 审核意见
     * @return 是否成功
     */
    boolean confirmFill(Long recordId, String reviewer, Map<String, Object> corrections, String comment);

    /**
     * 驳回回填结果
     *
     * @param recordId 回填记录ID
     * @param reviewer 审核人
     * @param reason 驳回原因
     * @return 是否成功
     */
    boolean rejectFill(Long recordId, String reviewer, String reason);

    /**
     * 获取待审核的回填任务
     *
     * @param reviewer 审核人（可选）
     * @return 待审核列表
     */
    java.util.List<CardFillRecord> getPendingReview(String reviewer);

    /**
     * 计算回填统计
     *
     * @return 统计数据
     */
    Map<String, Object> getStatistics();
}
