package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseInfo;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.CaseInfoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 案件信息服务实现类
 */
@Service
public class CaseInfoServiceImpl extends ServiceImpl<CaseInfoMapper, CaseInfo> implements CaseInfoService {

    @Override
    public List<CaseInfo> getCasesByHandlerId(Long handlerId) {
        return baseMapper.selectByHandlerId(handlerId);
    }

    @Override
    public List<CaseInfo> getCasesByHandlerName(String handlerName) {
        return baseMapper.selectByHandlerName(handlerName);
    }

    @Override
    public List<CaseInfo> getCasesByDepartmentId(Long departmentId) {
        return baseMapper.selectByDepartmentId(departmentId);
    }

    @Override
    public List<Map<String, Object>> countByCategory(Long departmentId) {
        return baseMapper.countByCategory(departmentId);
    }

    @Override
    public Long countByStatus(String status, Long departmentId) {
        return baseMapper.countByStatus(status, departmentId);
    }

    @Override
    public List<Map<String, Object>> countByAllStatus(Long departmentId) {
        return baseMapper.countByAllStatus(departmentId);
    }

    @Override
    public CaseInfo createCase(CaseInfo caseInfo) {
        caseInfo.setCreateTime(LocalDateTime.now());
        if (caseInfo.getStatus() == null) {
            caseInfo.setStatus(CaseInfo.STATUS_PENDING);
        }
        save(caseInfo);
        return caseInfo;
    }

    @Override
    public boolean updateCase(CaseInfo caseInfo) {
        caseInfo.setUpdateTime(LocalDateTime.now());
        return updateById(caseInfo);
    }

    @Override
    public CaseInfo getCaseByCaseNo(String caseNo) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseInfo::getCaseNo, caseNo);
        wrapper.eq(CaseInfo::getDeleted, 0);
        return getOne(wrapper);
    }
}
