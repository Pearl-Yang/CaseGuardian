package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CaseInfo;

import java.util.List;
import java.util.Map;

/**
 * 案件信息服务接口
 */
public interface CaseInfoService extends IService<CaseInfo> {
    
    /**
     * 根据承办人ID查询案件列表
     */
    List<CaseInfo> getCasesByHandlerId(Long handlerId);
    
    /**
     * 根据承办人姓名模糊查询
     */
    List<CaseInfo> getCasesByHandlerName(String handlerName);
    
    /**
     * 根据部门ID查询案件列表
     */
    List<CaseInfo> getCasesByDepartmentId(Long departmentId);
    
    /**
     * 根据案件分类统计数量
     */
    List<Map<String, Object>> countByCategory(Long departmentId);
    
    /**
     * 根据状态统计数量
     */
    Long countByStatus(String status, Long departmentId);
    
    /**
     * 统计各状态案件数量
     */
    List<Map<String, Object>> countByAllStatus(Long departmentId);
    
    /**
     * 创建案件
     */
    CaseInfo createCase(CaseInfo caseInfo);
    
    /**
     * 更新案件信息
     */
    boolean updateCase(CaseInfo caseInfo);
    
    /**
     * 根据案件编号查询
     */
    CaseInfo getCaseByCaseNo(String caseNo);
}
