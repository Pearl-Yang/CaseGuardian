package com.legal.government.service;

import com.legal.government.entity.QualityIssue;
import java.util.List;

/**
 * 质量问题服务接口
 */
public interface QualityIssueService {

    /**
     * 创建质量问题记录
     */
    void createIssue(QualityIssue issue);

    /**
     * 批量创建问题
     */
    void batchCreateIssues(List<QualityIssue> issues);

    /**
     * 根据任务ID查询所有问题
     */
    List<QualityIssue> getIssuesByTaskId(Long taskId);

    /**
     * 根据案件ID查询所有问题
     */
    List<QualityIssue> getIssuesByCaseId(Long caseId);

    /**
     * 处理问题（标记为处理中）
     */
    void processIssue(Long issueId, Long handlerId);

    /**
     * 解决问���
     */
    void resolveIssue(Long issueId, String remark);

    /**
     * 驳回问题
     */
    void rejectIssue(Long issueId, String reason);

    /**
     * 忽略问题
     */
    void ignoreIssue(Long issueId, String reason);

    /**
     * 查询待处理问题
     */
    List<QualityIssue> getPendingIssues();

    /**
     * 获取问题统计
     */
    List<QualityIssue> getIssueStatistics(Long taskId);
}
