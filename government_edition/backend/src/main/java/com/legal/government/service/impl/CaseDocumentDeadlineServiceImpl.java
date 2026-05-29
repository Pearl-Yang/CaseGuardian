package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseDocumentDeadline;
import com.legal.government.mapper.CaseDocumentDeadlineMapper;
import com.legal.government.service.CaseDocumentDeadlineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 案件文书期限服务实现
 */
@Service
public class CaseDocumentDeadlineServiceImpl extends ServiceImpl<CaseDocumentDeadlineMapper, CaseDocumentDeadline> implements CaseDocumentDeadlineService {

    @Resource
    private CaseDocumentDeadlineMapper deadlineMapper;

    @Override
    public List<CaseDocumentDeadline> getDeadlinesByDateRange(Long handlerId, LocalDate startDate, LocalDate endDate) {
        return deadlineMapper.selectByHandlerIdAndDateRange(handlerId, startDate, endDate);
    }

    @Override
    public List<CaseDocumentDeadline> getCaseDeadlines(Long caseId) {
        return deadlineMapper.selectByCaseId(caseId);
    }

    @Override
    public List<CaseDocumentDeadline> getUpcomingDeadlines(Long handlerId, Integer days) {
        LocalDate currentDate = LocalDate.now();
        LocalDate futureDate = currentDate.plusDays(days);
        Integer daysInt = days != null ? days : 30;
        return deadlineMapper.selectUpcomingDeadlines(handlerId, currentDate, daysInt);
    }

    @Override
    public List<CaseDocumentDeadline> getOverdueDeadlines(Long handlerId) {
        return deadlineMapper.selectOverdueDeadlines(handlerId);
    }

    @Override
    @Transactional
    public CaseDocumentDeadline createDeadline(CaseDocumentDeadline deadline) {
        deadline.setStatus(CaseDocumentDeadline.STATUS_PENDING);
        deadline.setCreateTime(LocalDateTime.now());
        deadline.setUpdateTime(LocalDateTime.now());
        deadlineMapper.insert(deadline);
        return deadline;
    }

    @Override
    @Transactional
    public boolean updateDeadline(CaseDocumentDeadline deadline) {
        deadline.setUpdateTime(LocalDateTime.now());
        return deadlineMapper.updateById(deadline) > 0;
    }

    @Override
    @Transactional
    public boolean markAsSubmitted(Long id) {
        CaseDocumentDeadline deadline = deadlineMapper.selectById(id);
        if (deadline == null) {
            return false;
        }
        deadline.setStatus(CaseDocumentDeadline.STATUS_COMPLETED);
        deadline.setSubmitTime(LocalDateTime.now());
        deadline.setUpdateTime(LocalDateTime.now());
        return deadlineMapper.updateById(deadline) > 0;
    }

    @Override
    public Map<String, Object> getDeadlineStatistics(Long handlerId) {
        Map<String, Object> stats = new HashMap<>();

        LocalDate today = LocalDate.now();

        // 待提交数量
        long pendingCount = deadlineMapper.selectCount(
                new LambdaQueryWrapper<CaseDocumentDeadline>()
                        .eq(CaseDocumentDeadline::getHandlerId, handlerId)
                        .eq(CaseDocumentDeadline::getStatus, CaseDocumentDeadline.STATUS_PENDING)
        );
        stats.put("pendingCount", pendingCount);

        // 即将到期（3天内）
        long upcomingCount = deadlineMapper.selectCount(
                new LambdaQueryWrapper<CaseDocumentDeadline>()
                        .eq(CaseDocumentDeadline::getHandlerId, handlerId)
                        .eq(CaseDocumentDeadline::getStatus, CaseDocumentDeadline.STATUS_PENDING)
                        .le(CaseDocumentDeadline::getDeadlineDate, today.plusDays(3))
                        .ge(CaseDocumentDeadline::getDeadlineDate, today)
        );
        stats.put("upcomingCount", upcomingCount);

        // 已超期数量
        long overdueCount = deadlineMapper.selectCount(
                new LambdaQueryWrapper<CaseDocumentDeadline>()
                        .eq(CaseDocumentDeadline::getHandlerId, handlerId)
                        .eq(CaseDocumentDeadline::getStatus, CaseDocumentDeadline.STATUS_OVERDUE)
        );
        stats.put("overdueCount", overdueCount);

        // 已完成数量
        long completedCount = deadlineMapper.selectCount(
                new LambdaQueryWrapper<CaseDocumentDeadline>()
                        .eq(CaseDocumentDeadline::getHandlerId, handlerId)
                        .eq(CaseDocumentDeadline::getStatus, CaseDocumentDeadline.STATUS_COMPLETED)
        );
        stats.put("completedCount", completedCount);

        return stats;
    }
}
