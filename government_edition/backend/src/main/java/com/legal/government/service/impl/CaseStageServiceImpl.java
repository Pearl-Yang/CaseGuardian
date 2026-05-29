package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.CaseStage;
import com.legal.government.mapper.CaseStageMapper;
import com.legal.government.service.CaseStageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件阶段服务实现
 * 用于个案全景地图
 */
@Service
public class CaseStageServiceImpl implements CaseStageService {

    @Autowired
    private CaseStageMapper caseStageMapper;

    @Override
    public List<CaseStage> getStagesByCaseId(Long caseId) {
        return caseStageMapper.selectByCaseIdOrderByOrder(caseId);
    }

    @Override
    @Transactional
    public void initCaseStages(Long caseId, String caseType) {
        // 根据案件类型初始化阶段
        // 民事案件：收案 -> 立案 -> 审理 -> 判决 -> 执行 -> 结案
        // 刑事案件：收案 -> 立案 -> 侦查 -> 起诉 -> 审判 -> 结案
        // 行政案件：收案 -> 立案 -> 审查 -> 判决 -> 结案
        
        List<CaseStage> defaultStages = getDefaultStagesByType(caseType);
        
        for (int i = 0; i < defaultStages.size(); i++) {
            CaseStage stage = defaultStages.get(i);
            stage.setCaseId(caseId);
            stage.setStageOrder(i + 1);
            stage.setStatus("pending");
            stage.setSelfCheckStatus("unchecked");
            stage.setIsWarning(false);
            stage.setCreateTime(LocalDateTime.now());
            caseStageMapper.insert(stage);
        }
    }

    @Override
    @Transactional
    public void updateStageStatus(Long stageId, String status) {
        CaseStage stage = caseStageMapper.selectById(stageId);
        if (stage != null) {
            stage.setStatus(status);
            if ("completed".equals(status)) {
                stage.setEndTime(LocalDateTime.now());
            }
            caseStageMapper.updateById(stage);
        }
    }

    @Override
    @Transactional
    public CaseStage selfCheck(Long stageId, Long checkerId, String notes) {
        CaseStage stage = caseStageMapper.selectById(stageId);
        if (stage != null) {
            stage.setSelfCheckStatus("passed");
            stage.setSelfCheckTime(LocalDateTime.now());
            stage.setSelfCheckerId(checkerId);
            stage.setSelfCheckNotes(notes);
            caseStageMapper.updateById(stage);
        }
        return stage;
    }

    @Override
    @Transactional
    public void completeStage(Long stageId) {
        CaseStage stage = caseStageMapper.selectById(stageId);
        if (stage != null) {
            stage.setStatus("completed");
            stage.setEndTime(LocalDateTime.now());
            caseStageMapper.updateById(stage);
            
            // 启动下一阶段
            startNextStage(stage.getCaseId(), stage.getStageOrder());
        }
    }

    @Override
    public CaseStage getCurrentStage(Long caseId) {
        return caseStageMapper.selectCurrentStage(caseId);
    }

    @Override
    public List<CaseStage> getWarningStages() {
        return caseStageMapper.selectWarningStages();
    }

    @Override
    public List<CaseStage> getStageStatistics(Long caseId) {
        return caseStageMapper.selectStageStatistics(caseId);
    }

    /**
     * 根据案件类型获取默认阶段配置
     */
    private List<CaseStage> getDefaultStagesByType(String caseType) {
        // 这里可以根据不同案件类型返回不同阶段配置
        // 目前使用通用配置
        return List.of(
            createStage("receiving", "收案", 1),
            createStage("filing", "立案", 2),
            createStage("review", "审查", 3),
            createStage("prosecution", "起诉/审理", 4),
            createStage("trial", "判决", 5),
            createStage("completion", "结案", 6)
        );
    }

    /**
     * 创建阶段配置
     */
    private CaseStage createStage(String code, String name, int order) {
        CaseStage stage = new CaseStage();
        stage.setStageCode(code);
        stage.setStageName(name);
        stage.setStageOrder(order);
        return stage;
    }

    /**
     * 启动下一阶段
     */
    private void startNextStage(Long caseId, int currentOrder) {
        LambdaQueryWrapper<CaseStage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseStage::getCaseId, caseId)
               .eq(CaseStage::getStageOrder, currentOrder + 1)
               .eq(CaseStage::getDeleted, false);
        
        CaseStage nextStage = caseStageMapper.selectOne(wrapper);
        if (nextStage != null) {
            nextStage.setStatus("processing");
            nextStage.setStartTime(LocalDateTime.now());
            caseStageMapper.updateById(nextStage);
        }
    }
}
