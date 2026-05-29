package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.SupervisionCase;
import java.util.List;
import java.util.Map;

/**
 * 协同监督案件服务接口
 */
public interface SupervisionCaseService extends IService<SupervisionCase> {
    
    /**
     * 创建监督案件
     */
    SupervisionCase createSupervisionCase(SupervisionCase supervisionCase);
    
    /**
     * 更新监督案件
     */
    void updateSupervisionCase(SupervisionCase supervisionCase);
    
    /**
     * 获取监督案件详情
     */
    SupervisionCase getSupervisionCaseDetail(Long id);
    
    /**
     * 获取监督案件列表
     */
    List<SupervisionCase> getSupervisionCaseList(Map<String, Object> params);
    
    /**
     * 获取预警案件列表
     */
    List<SupervisionCase> getWarningCases();
    
    /**
     * 获取即将超期案件
     */
    List<SupervisionCase> getExpiringCases(int daysAhead);
    
    /**
     * 计算并更新预警状态
     */
    void calculateWarningLevels();
    
    /**
     * 发起督办
     */
    void startSupervision(Long caseId, String note);
    
    /**
     * 结束督办
     */
    void endSupervision(Long caseId, String note);
    
    /**
     * 获取统计数据
     */
    Map<String, Object> getStatistics();
    
    /**
     * 根据案件编号获取或创建监督案件
     */
    SupervisionCase getOrCreateByCaseNo(String caseNo, Long caseId, String caseName);
}
