package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AssessmentDetail;
import com.legal.government.mapper.AssessmentDetailMapper;
import com.legal.government.service.AssessmentDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 考核明细服务实现类
 */
@Service
public class AssessmentDetailServiceImpl extends ServiceImpl<AssessmentDetailMapper, AssessmentDetail> 
        implements AssessmentDetailService {
    
    @Autowired
    private AssessmentDetailMapper detailMapper;
    
    @Override
    public List<AssessmentDetail> getDetailsByAssessmentId(Long assessmentId) {
        LambdaQueryWrapper<AssessmentDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentDetail::getAssessmentId, assessmentId)
               .orderByAsc(AssessmentDetail::getId);
        return detailMapper.selectList(wrapper);
    }
    
    @Override
    public AssessmentDetail createDetail(AssessmentDetail detail) {
        detailMapper.insert(detail);
        return detail;
    }
    
    @Override
    @Transactional
    public void batchCreateDetails(List<AssessmentDetail> details) {
        if (!details.isEmpty()) {
            detailMapper.batchInsert(details);
        }
    }
    
    @Override
    public boolean updateCaseScore(Long detailId, BigDecimal timeLimitScore, 
                                   BigDecimal documentScore, BigDecimal processScore, BigDecimal archiveScore) {
        AssessmentDetail detail = detailMapper.selectById(detailId);
        if (detail == null) {
            return false;
        }
        
        detail.setTimeLimitScore(timeLimitScore);
        detail.setDocumentScore(documentScore);
        detail.setProcessScore(processScore);
        detail.setArchiveScore(archiveScore);
        
        return detailMapper.updateById(detail) > 0;
    }
    
    @Override
    @Transactional
    public void recalculateScores(Long assessmentId) {
        // TODO: 重新计算所有案件得分
        // 此功能可根据需要后续完善
    }
    
    @Override
    public List<AssessmentDetail> getOverdueCases(Long assessmentId) {
        return detailMapper.selectOverdueCases(assessmentId);
    }
    
    @Override
    public List<AssessmentDetail> getArchiveOverdueCases(Long assessmentId) {
        return detailMapper.selectArchiveOverdueCases(assessmentId);
    }
    
    @Override
    public AssessmentDetail getCaseDetail(Long assessmentId, Long caseId) {
        LambdaQueryWrapper<AssessmentDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentDetail::getAssessmentId, assessmentId)
               .eq(AssessmentDetail::getCaseId, caseId);
        return detailMapper.selectOne(wrapper);
    }
    
    @Override
    public Map<String, Object> calculateSummary(Long assessmentId) {
        return detailMapper.calculateAssessmentStats(assessmentId);
    }
}
