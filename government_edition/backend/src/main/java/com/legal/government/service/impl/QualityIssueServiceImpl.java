package com.legal.government.service.impl;

import com.legal.government.entity.QualityIssue;
import com.legal.government.mapper.QualityIssueMapper;
import com.legal.government.service.QualityIssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 质量问题服务实现
 */
@Service
public class QualityIssueServiceImpl implements QualityIssueService {

    @Autowired
    private QualityIssueMapper qualityIssueMapper;

    @Override
    @Transactional
    public void createIssue(QualityIssue issue) {
        issue.setCreateTime(LocalDateTime.now());
        qualityIssueMapper.insert(issue);
    }

    @Override
    @Transactional
    public void batchCreateIssues(List<QualityIssue> issues) {
        for (QualityIssue issue : issues) {
            issue.setCreateTime(LocalDateTime.now());
            qualityIssueMapper.insert(issue);
        }
    }

    @Override
    public List<QualityIssue> getIssuesByTaskId(Long taskId) {
        return qualityIssueMapper.selectByTaskId(taskId);
    }

    @Override
    public List<QualityIssue> getIssuesByCaseId(Long caseId) {
        return qualityIssueMapper.selectByCaseId(caseId);
    }

    @Override
    @Transactional
    public void processIssue(Long issueId, Long handlerId) {
        QualityIssue issue = qualityIssueMapper.selectById(issueId);
        if (issue != null) {
            issue.setStatus("processing");
            issue.setHandlerId(handlerId);
            issue.setUpdateTime(LocalDateTime.now());
            qualityIssueMapper.updateById(issue);
        }
    }

    @Override
    @Transactional
    public void resolveIssue(Long issueId, String remark) {
        QualityIssue issue = qualityIssueMapper.selectById(issueId);
        if (issue != null) {
            issue.setStatus("resolved");
            issue.setHandlerRemark(remark);
            issue.setResolveTime(LocalDateTime.now());
            issue.setUpdateTime(LocalDateTime.now());
            qualityIssueMapper.updateById(issue);
        }
    }

    @Override
    @Transactional
    public void rejectIssue(Long issueId, String reason) {
        QualityIssue issue = qualityIssueMapper.selectById(issueId);
        if (issue != null) {
            issue.setStatus("rejected");
            issue.setIgnoreReason(reason);
            issue.setUpdateTime(LocalDateTime.now());
            qualityIssueMapper.updateById(issue);
        }
    }

    @Override
    @Transactional
    public void ignoreIssue(Long issueId, String reason) {
        QualityIssue issue = qualityIssueMapper.selectById(issueId);
        if (issue != null) {
            issue.setIsIgnored(true);
            issue.setIgnoreReason(reason);
            issue.setUpdateTime(LocalDateTime.now());
            qualityIssueMapper.updateById(issue);
        }
    }

    @Override
    public List<QualityIssue> getPendingIssues() {
        return qualityIssueMapper.selectPendingIssues();
    }

    @Override
    public List<QualityIssue> getIssueStatistics(Long taskId) {
        return qualityIssueMapper.selectIssueLevelStatistics(taskId);
    }
}
