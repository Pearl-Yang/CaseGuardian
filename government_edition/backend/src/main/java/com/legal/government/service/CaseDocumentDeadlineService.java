package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CaseDocumentDeadline;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 案件文书期限服务接口
 */
public interface CaseDocumentDeadlineService extends IService<CaseDocumentDeadline> {

    /**
     * 获取用户在指定日期范围内的文书期限
     */
    List<CaseDocumentDeadline> getDeadlinesByDateRange(Long handlerId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取案件的文书期限列表
     */
    List<CaseDocumentDeadline> getCaseDeadlines(Long caseId);

    /**
     * 获取即将到期的文书期限
     */
    List<CaseDocumentDeadline> getUpcomingDeadlines(Long handlerId, Integer days);

    /**
     * 获取超期的文书期限
     */
    List<CaseDocumentDeadline> getOverdueDeadlines(Long handlerId);

    /**
     * 创建文书期限
     */
    CaseDocumentDeadline createDeadline(CaseDocumentDeadline deadline);

    /**
     * 更新文书期限
     */
    boolean updateDeadline(CaseDocumentDeadline deadline);

    /**
     * 标记文书已提交
     */
    boolean markAsSubmitted(Long id);

    /**
     * 获取文书期限统计
     */
    Map<String, Object> getDeadlineStatistics(Long handlerId);
}
