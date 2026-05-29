package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseDeadline;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.CaseStage;
import com.legal.government.mapper.CaseDeadlineMapper;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.mapper.CaseStageMapper;
import com.legal.government.service.CaseFlowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 案件流程管理服务实现
 */
@Service
public class CaseFlowServiceImpl extends ServiceImpl<CaseInfoMapper, CaseInfo> implements CaseFlowService {

    @Resource
    private CaseStageMapper caseStageMapper;

    @Resource
    private CaseDeadlineMapper caseDeadlineMapper;

    @Override
    public List<CaseStage> getStagesByCaseId(Long caseId) {
        return caseStageMapper.selectList(
            new LambdaQueryWrapper<CaseStage>()
                .eq(CaseStage::getCaseId, caseId)
                .orderByAsc(CaseStage::getStageOrder)
        );
    }

    @Override
    public CaseStage getStageByCaseIdAndCode(Long caseId, String stageCode) {
        return caseStageMapper.selectOne(
            new LambdaQueryWrapper<CaseStage>()
                .eq(CaseStage::getCaseId, caseId)
                .eq(CaseStage::getStageCode, stageCode)
        );
    }

    @Override
    public CaseStage getCurrentStage(Long caseId) {
        CaseInfo caseInfo = baseMapper.selectById(caseId);
        if (caseInfo == null || caseInfo.getCurrentStageCode() == null) {
            return null;
        }
        return getStageByCaseIdAndCode(caseId, caseInfo.getCurrentStageCode());
    }

    @Override
    @Transactional
    public boolean updateCaseStage(Long caseId, String stageCode, LocalDate startDate, String remark) {
        CaseStage stage = getStageByCaseIdAndCode(caseId, stageCode);
        if (stage == null) {
            return false;
        }

        stage.setStatus(CaseStage.STATUS_IN_PROGRESS);
        stage.setStartDate(startDate != null ? startDate : LocalDate.now());
        if (remark != null) {
            stage.setRemark(remark);
        }
        stage.setUpdateTime(LocalDateTime.now());

        caseStageMapper.updateById(stage);

        // 更新案件的当前阶段
        CaseInfo caseInfo = baseMapper.selectById(caseId);
        if (caseInfo != null) {
            caseInfo.setCurrentStageCode(stageCode);
            caseInfo.setCurrentStageName(stage.getStageName());
            caseInfo.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(caseInfo);
        }

        return true;
    }

    @Override
    @Transactional
    public boolean advanceToNextStage(Long caseId, String remark) {
        List<CaseStage> stages = getStagesByCaseId(caseId);
        if (stages.isEmpty()) {
            return false;
        }

        CaseStage currentStage = getCurrentStage(caseId);
        if (currentStage == null) {
            // 如果没有当前阶段，设置第一个阶段为当前阶段
            CaseStage firstStage = stages.get(0);
            return updateCaseStage(caseId, firstStage.getStageCode(), LocalDate.now(), remark);
        }

        // 查找当前阶段的下一个阶段
        Integer currentOrder = currentStage.getStageOrder();
        for (CaseStage stage : stages) {
            if (stage.getStageOrder() > currentOrder) {
                // 完成当前阶段
                currentStage.setStatus(CaseStage.STATUS_COMPLETED);
                currentStage.setEndDate(LocalDate.now());
                currentStage.setUpdateTime(LocalDateTime.now());
                caseStageMapper.updateById(currentStage);

                // 开始下一阶段
                return updateCaseStage(caseId, stage.getStageCode(), LocalDate.now(), remark);
            }
        }

        // 如果没有下一阶段，完成当前案件
        currentStage.setStatus(CaseStage.STATUS_COMPLETED);
        currentStage.setEndDate(LocalDate.now());
        currentStage.setUpdateTime(LocalDateTime.now());
        caseStageMapper.updateById(currentStage);

        // 更新案件状态为已结案
        CaseInfo caseInfo = baseMapper.selectById(caseId);
        if (caseInfo != null) {
            caseInfo.setStatus(CaseInfo.STATUS_CLOSED);
            caseInfo.setClosedDate(LocalDate.now());
            caseInfo.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(caseInfo);
        }

        return true;
    }

    @Override
    @Transactional
    public boolean initializeCaseStages(CaseInfo caseInfo) {
        // 根据案件分类获取对应的阶段列表
        List<Map<String, Object>> stageTemplates = getStageTemplates(caseInfo.getCaseCategory());

        for (Map<String, Object> template : stageTemplates) {
            CaseStage stage = new CaseStage();
            stage.setCaseId(caseInfo.getId());
            stage.setStageCode((String) template.get("stageCode"));
            stage.setStageName((String) template.get("stageName"));
            stage.setCaseType(caseInfo.getCaseCategory());
            stage.setStageOrder((Integer) template.get("stageOrder"));
            stage.setLegalDeadlineDays((Integer) template.get("deadlineDays"));
            stage.setStatus(CaseStage.STATUS_PENDING);
            stage.setCreateTime(LocalDateTime.now());
            stage.setUpdateTime(LocalDateTime.now());

            // 第一个阶段设置为进行中
            if ((Integer) template.get("stageOrder") == 1) {
                stage.setStatus(CaseStage.STATUS_IN_PROGRESS);
                stage.setStartDate(caseInfo.getFilingDate() != null ? caseInfo.getFilingDate() : LocalDate.now());

                // 更新案件的当前阶段
                caseInfo.setCurrentStageCode(stage.getStageCode());
                caseInfo.setCurrentStageName(stage.getStageName());
                caseInfo.setStatus(CaseInfo.STATUS_IN_PROGRESS);
                baseMapper.updateById(caseInfo);
            }

            caseStageMapper.insert(stage);

            // 为阶段创建期限节点
            createDeadlinesForStage(stage, caseInfo);
        }

        return true;
    }

    /**
     * 根据案件分类获取阶段模板
     */
    private List<Map<String, Object>> getStageTemplates(String caseCategory) {
        List<Map<String, Object>> templates = new ArrayList<>();

        // 通用阶段模板
        Map<String, Object> acceptance = new HashMap<>();
        acceptance.put("stageCode", CaseStage.STAGE_FILING);
        acceptance.put("stageName", "受理阶段");
        acceptance.put("stageOrder", 1);
        acceptance.put("deadlineDays", 7);
        templates.add(acceptance);

        Map<String, Object> preTrial = new HashMap<>();
        preTrial.put("stageCode", CaseStage.STAGE_PRE_TRIAL);
        preTrial.put("stageName", "审理前准备");
        preTrial.put("stageOrder", 2);
        preTrial.put("deadlineDays", 30);
        templates.add(preTrial);

        Map<String, Object> trial = new HashMap<>();
        trial.put("stageCode", CaseStage.STAGE_TRIAL);
        trial.put("stageName", "开庭审理");
        trial.put("stageOrder", 3);
        trial.put("deadlineDays", 180);
        templates.add(trial);

        Map<String, Object> judgment = new HashMap<>();
        judgment.put("stageCode", CaseStage.STAGE_JUDGMENT);
        judgment.put("stageName", "裁判阶段");
        judgment.put("stageOrder", 4);
        judgment.put("deadlineDays", 15);
        templates.add(judgment);

        // 民事案件特有阶段
        if (CaseStage.CASE_TYPE_CIVIL.equals(caseCategory) || "CIVIL".equals(caseCategory)) {
            Map<String, Object> appeal = new HashMap<>();
            appeal.put("stageCode", CaseStage.STAGE_APPEAL);
            appeal.put("stageName", "上诉阶段");
            appeal.put("stageOrder", 5);
            appeal.put("deadlineDays", 90);
            templates.add(appeal);

            Map<String, Object> execution = new HashMap<>();
            execution.put("stageCode", CaseStage.STAGE_EXECUTION);
            execution.put("stageName", "执行阶段");
            execution.put("stageOrder", 6);
            execution.put("deadlineDays", 180);
            templates.add(execution);
        }

        // 刑事案件特有阶段
        if (CaseStage.CASE_TYPE_CRIMINAL.equals(caseCategory) || "CRIMINAL".equals(caseCategory)) {
            Map<String, Object> appeal = new HashMap<>();
            appeal.put("stageCode", CaseStage.STAGE_APPEAL);
            appeal.put("stageName", "上诉阶段");
            appeal.put("stageOrder", 5);
            appeal.put("deadlineDays", 60);
            templates.add(appeal);

            Map<String, Object> execution = new HashMap<>();
            execution.put("stageCode", CaseStage.STAGE_EXECUTION);
            execution.put("stageName", "执行阶段");
            execution.put("stageOrder", 6);
            execution.put("deadlineDays", 30);
            templates.add(execution);
        }

        // 行政案件特有阶段
        if (CaseStage.CASE_TYPE_ADMINISTRATIVE.equals(caseCategory) || "ADMINISTRATIVE".equals(caseCategory)) {
            Map<String, Object> appeal = new HashMap<>();
            appeal.put("stageCode", CaseStage.STAGE_APPEAL);
            appeal.put("stageName", "上诉阶段");
            appeal.put("stageOrder", 5);
            appeal.put("deadlineDays", 90);
            templates.add(appeal);

            Map<String, Object> execution = new HashMap<>();
            execution.put("stageCode", CaseStage.STAGE_EXECUTION);
            execution.put("stageName", "执行阶段");
            execution.put("stageOrder", 6);
            execution.put("deadlineDays", 180);
            templates.add(execution);
        }

        // 结案归档
        Map<String, Object> closed = new HashMap<>();
        closed.put("stageCode", CaseStage.STAGE_CLOSED);
        closed.put("stageName", "结案归档");
        closed.put("stageOrder", templates.size() + 1);
        closed.put("deadlineDays", 30);
        templates.add(closed);

        return templates;
    }

    /**
     * 为阶段创建期限节点
     */
    private void createDeadlinesForStage(CaseStage stage, CaseInfo caseInfo) {
        List<Map<String, Object>> nodeTemplates = getNodeTemplates(stage.getStageCode());

        for (Map<String, Object> template : nodeTemplates) {
            CaseDeadline deadline = new CaseDeadline();
            deadline.setCaseId(stage.getCaseId());
            deadline.setStageCode(stage.getStageCode());
            deadline.setStageName(stage.getStageName());
            deadline.setNodeOrder((Integer) template.get("nodeOrder"));
            deadline.setNodeName((String) template.get("nodeName"));
            deadline.setLegalDeadlineDays((Integer) template.get("deadlineDays"));
            deadline.setRemindAheadDays((Integer) template.get("remindDays"));
            deadline.setStatus(CaseDeadline.STATUS_PENDING);
            deadline.setCreateTime(LocalDateTime.now());
            deadline.setUpdateTime(LocalDateTime.now());

            // 计算截止日期
            if (stage.getStartDate() != null) {
                deadline.setDeadlineDate(stage.getStartDate().plusDays((Integer) template.get("deadlineDays")));
            }

            caseDeadlineMapper.insert(deadline);
        }
    }

    /**
     * 获取阶段节点模板
     */
    private List<Map<String, Object>> getNodeTemplates(String stageCode) {
        List<Map<String, Object>> templates = new ArrayList<>();

        if (CaseStage.STAGE_FILING.equals(stageCode)) {
            addNode(templates, 1, "起诉材料审查", 7, 3);
            addNode(templates, 2, "决定立案/不予立案", 7, 2);
            addNode(templates, 3, "送达受理通知", 5, 2);
        } else if (CaseStage.STAGE_PRE_TRIAL.equals(stageCode)) {
            addNode(templates, 1, "送达起诉状副本", 5, 2);
            addNode(templates, 2, "被告答辩", 15, 5);
            addNode(templates, 3, "确定举证期限", 15, 5);
            addNode(templates, 4, "组织庭前会议", 3, 1);
        } else if (CaseStage.STAGE_TRIAL.equals(stageCode)) {
            addNode(templates, 1, "送达开庭传票", 3, 1);
            addNode(templates, 2, "公开审理公告", 3, 1);
            addNode(templates, 3, "法庭调查", 1, 0);
            addNode(templates, 4, "法庭辩论", 1, 0);
        } else if (CaseStage.STAGE_JUDGMENT.equals(stageCode)) {
            addNode(templates, 1, "合议庭评议", 5, 2);
            addNode(templates, 2, "宣告判决", 10, 3);
            addNode(templates, 3, "送达判决书", 10, 3);
            addNode(templates, 4, "上诉期届满", 15, 5);
        } else if (CaseStage.STAGE_APPEAL.equals(stageCode)) {
            addNode(templates, 1, "当事人上诉", 15, 5);
            addNode(templates, 2, "移送二审", 10, 3);
            addNode(templates, 3, "二审审理", 90, 30);
            addNode(templates, 4, "二审判决生效", 15, 5);
        } else if (CaseStage.STAGE_EXECUTION.equals(stageCode)) {
            addNode(templates, 1, "强制执行申请", 2 * 365, 30);
            addNode(templates, 2, "执行实施", 180, 30);
            addNode(templates, 3, "执行结案", 30, 10);
        } else if (CaseStage.STAGE_CLOSED.equals(stageCode)) {
            addNode(templates, 1, "案件归档", 30, 10);
        }

        return templates;
    }

    private void addNode(List<Map<String, Object>> templates, int order, String name, int deadline, int remindDays) {
        Map<String, Object> node = new HashMap<>();
        node.put("nodeOrder", order);
        node.put("nodeName", name);
        node.put("deadlineDays", deadline);
        node.put("remindDays", remindDays);
        templates.add(node);
    }

    @Override
    public Map<String, Object> getCaseDeadlineOverview(Long caseId) {
        Map<String, Object> overview = new HashMap<>();

        List<CaseDeadline> deadlines = caseDeadlineMapper.selectList(
            new LambdaQueryWrapper<CaseDeadline>()
                .eq(CaseDeadline::getCaseId, caseId)
                .orderByAsc(CaseDeadline::getStageCode, CaseDeadline::getNodeOrder)
        );

        List<Map<String, Object>> pending = new ArrayList<>();
        List<Map<String, Object>> overdue = new ArrayList<>();
        List<Map<String, Object>> completed = new ArrayList<>();

        for (CaseDeadline deadline : deadlines) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", deadline.getId());
            item.put("stageCode", deadline.getStageCode());
            item.put("stageName", deadline.getStageName());
            item.put("nodeName", deadline.getNodeName());
            item.put("deadlineDate", deadline.getDeadlineDate());
            item.put("status", deadline.getStatus());

            if (CaseDeadline.STATUS_COMPLETED.equals(deadline.getStatus())) {
                completed.add(item);
            } else if (CaseDeadline.STATUS_OVERDUE.equals(deadline.getStatus())) {
                overdue.add(item);
            } else {
                pending.add(item);
            }
        }

        overview.put("pending", pending);
        overview.put("overdue", overdue);
        overview.put("completed", completed);
        overview.put("pendingCount", pending.size());
        overview.put("overdueCount", overdue.size());
        overview.put("completedCount", completed.size());

        return overview;
    }

    @Override
    public Integer getCaseProgressPercentage(Long caseId) {
        List<CaseStage> stages = getStagesByCaseId(caseId);
        if (stages.isEmpty()) {
            return 0;
        }

        int completedCount = 0;
        for (CaseStage stage : stages) {
            if (CaseStage.STATUS_COMPLETED.equals(stage.getStatus())) {
                completedCount++;
            }
        }

        return (int) Math.round((double) completedCount / stages.size() * 100);
    }

    @Override
    @Transactional
    public boolean batchUpdateCaseStatus(List<Long> caseIds, String newStatus) {
        for (Long caseId : caseIds) {
            CaseInfo caseInfo = baseMapper.selectById(caseId);
            if (caseInfo != null) {
                caseInfo.setStatus(newStatus);
                caseInfo.setUpdateTime(LocalDateTime.now());

                if (CaseInfo.STATUS_CLOSED.equals(newStatus)) {
                    caseInfo.setClosedDate(LocalDate.now());
                } else if (CaseInfo.STATUS_ARCHIVED.equals(newStatus)) {
                    caseInfo.setArchivedDate(LocalDate.now());
                }

                baseMapper.updateById(caseInfo);
            }
        }
        return true;
    }

    @Override
    public IPage<CaseInfo> getPendingCases(Page<CaseInfo> page, Long handlerId, Long departmentId) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_PENDING);

        if (handlerId != null) {
            wrapper.eq(CaseInfo::getHandlerId, handlerId);
        }
        if (departmentId != null) {
            wrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }

        wrapper.orderByDesc(CaseInfo::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<CaseInfo> getInProgressCases(Page<CaseInfo> page, Long handlerId, Long departmentId) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_IN_PROGRESS);

        if (handlerId != null) {
            wrapper.eq(CaseInfo::getHandlerId, handlerId);
        }
        if (departmentId != null) {
            wrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }

        wrapper.orderByDesc(CaseInfo::getUpdateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<CaseInfo> getClosedCases(Page<CaseInfo> page, Long handlerId, Long departmentId) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_CLOSED);

        if (handlerId != null) {
            wrapper.eq(CaseInfo::getHandlerId, handlerId);
        }
        if (departmentId != null) {
            wrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }

        wrapper.orderByDesc(CaseInfo::getClosedDate);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<CaseInfo> getCasesByHandlerName(Page<CaseInfo> page, String handlerName) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        if (handlerName != null && !handlerName.isEmpty()) {
            wrapper.like(CaseInfo::getHandlerName, handlerName);
        }
        wrapper.orderByDesc(CaseInfo::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<CaseInfo> getCasesByDepartment(Page<CaseInfo> page, Long departmentId) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        if (departmentId != null) {
            wrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }
        wrapper.orderByDesc(CaseInfo::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> getCaseStatistics(Long departmentId) {
        Map<String, Object> stats = new HashMap<>();

        // 待处理案件数
        LambdaQueryWrapper<CaseInfo> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_PENDING);
        if (departmentId != null) {
            pendingWrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }
        long pendingCount = baseMapper.selectCount(pendingWrapper);
        stats.put("pendingCount", pendingCount);

        // 进行中案件数
        LambdaQueryWrapper<CaseInfo> inProgressWrapper = new LambdaQueryWrapper<>();
        inProgressWrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_IN_PROGRESS);
        if (departmentId != null) {
            inProgressWrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }
        long inProgressCount = baseMapper.selectCount(inProgressWrapper);
        stats.put("inProgressCount", inProgressCount);

        // 已结案案件数
        LambdaQueryWrapper<CaseInfo> closedWrapper = new LambdaQueryWrapper<>();
        closedWrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_CLOSED);
        if (departmentId != null) {
            closedWrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }
        long closedCount = baseMapper.selectCount(closedWrapper);
        stats.put("closedCount", closedCount);

        // 已归档案件数
        LambdaQueryWrapper<CaseInfo> archivedWrapper = new LambdaQueryWrapper<>();
        archivedWrapper.eq(CaseInfo::getStatus, CaseInfo.STATUS_ARCHIVED);
        if (departmentId != null) {
            archivedWrapper.eq(CaseInfo::getDepartmentId, departmentId);
        }
        long archivedCount = baseMapper.selectCount(archivedWrapper);
        stats.put("archivedCount", archivedCount);

        // 总案件数
        stats.put("totalCount", pendingCount + inProgressCount + closedCount + archivedCount);

        // 按案件分类统计
        List<Map<String, Object>> categoryStats = baseMapper.countByCategory(departmentId);
        stats.put("categoryStats", categoryStats);

        return stats;
    }
}
