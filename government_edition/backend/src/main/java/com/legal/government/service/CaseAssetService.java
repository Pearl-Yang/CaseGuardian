package com.legal.government.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseAsset;
import com.legal.government.entity.CaseInfo;
import com.legal.government.mapper.CaseAssetMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 财物服务类
 */
@Slf4j
@Service
public class CaseAssetService extends ServiceImpl<CaseAssetMapper, CaseAsset> {

    @Resource
    @Lazy
    private AssetSyncService assetSyncService;

    @Resource
    private CaseInfoService caseInfoService;

    /**
     * 根据案件ID查询财物列表
     */
    public List<CaseAsset> getAssetsByCaseId(Long caseId) {
        return baseMapper.selectByCaseId(caseId);
    }

    /**
     * 根据财物类型统计数量
     */
    public List<Map<String, Object>> countByAssetType(Long caseId) {
        return baseMapper.countByAssetType(caseId);
    }

    /**
     * 根据财物状态统计数量
     */
    public List<Map<String, Object>> countByStatus(Long caseId) {
        return baseMapper.countByStatus(caseId);
    }

    /**
     * 统计财物总价值
     */
    public BigDecimal getTotalValue(Long caseId) {
        BigDecimal value = baseMapper.sumTotalValue(caseId);
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * 根据保管人查询财物
     */
    public List<CaseAsset> getAssetsByCustodian(String custodian) {
        return baseMapper.selectByCustodian(custodian);
    }

    /**
     * 查询即将到期财物
     */
    public List<CaseAsset> getExpiringAssets(Integer daysBefore) {
        return baseMapper.selectExpiringAssets(daysBefore);
    }

    /**
     * 根据财物类型查询
     */
    public List<CaseAsset> getAssetsByType(String assetType) {
        LambdaQueryWrapper<CaseAsset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseAsset::getAssetType, assetType);
        wrapper.eq(CaseAsset::getDeleted, 0);
        wrapper.orderByDesc(CaseAsset::getCreateTime);
        return list(wrapper);
    }

    /**
     * 根据状态查询
     */
    public List<CaseAsset> getAssetsByStatus(String status) {
        LambdaQueryWrapper<CaseAsset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseAsset::getStatus, status);
        wrapper.eq(CaseAsset::getDeleted, 0);
        wrapper.orderByDesc(CaseAsset::getCreateTime);
        return list(wrapper);
    }

    /**
     * 新增财物信息
     */
    @Transactional
    public boolean addAsset(CaseAsset asset) {
        asset.setCreateTime(LocalDateTime.now());
        boolean result = save(asset);

        // 同步到部门负责人和全院
        if (result) {
            try {
                assetSyncService.syncAssetCreate(asset, null, "system");
                log.info("财物新增已同步: assetId={}", asset.getId());
            } catch (Exception e) {
                log.error("财物同步失败: assetId={}", asset.getId(), e);
            }
        }

        return result;
    }

    /**
     * 更新财物信息
     */
    @Transactional
    public boolean updateAsset(CaseAsset asset) {
        asset.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(asset);

        // 同步到部门负责人和全院
        if (result) {
            try {
                assetSyncService.syncAssetUpdate(asset, null, "system", "财物信息变更");
                log.info("财物更新已同步: assetId={}", asset.getId());
            } catch (Exception e) {
                log.error("财物同步失败: assetId={}", asset.getId(), e);
            }
        }

        return result;
    }

    /**
     * 确认财物（承办人确认后调用）
     */
    @Transactional
    public boolean confirmAsset(CaseAsset asset) {
        boolean result = updateById(asset);

        if (result) {
            try {
                assetSyncService.confirmAssetChange(asset, null, "system");
                log.info("财物确认已同步: assetId={}", asset.getId());
            } catch (Exception e) {
                log.error("财物确认同步失败: assetId={}", asset.getId(), e);
            }
        }

        return result;
    }

    /**
     * 删除财物信息（逻辑删除）
     */
    @Transactional
    public boolean deleteAsset(Long id) {
        CaseAsset asset = getById(id);
        if (asset == null) {
            throw new RuntimeException("财物不存在");
        }
        return removeById(id);
    }

    /**
     * 批量删除财物
     */
    @Transactional
    public boolean batchDeleteAssets(List<Long> ids) {
        return removeByIds(ids);
    }

    /**
     * 获取财物统计信息（案件级别）
     */
    public Map<String, Object> getAssetStatistics(Long caseId) {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        // 总数量
        long totalCount = count(new LambdaQueryWrapper<CaseAsset>()
            .eq(CaseAsset::getCaseId, caseId)
            .eq(CaseAsset::getDeleted, 0));
        stats.put("totalCount", totalCount);
        
        // 总价值
        BigDecimal totalValue = getTotalValue(caseId);
        stats.put("totalValue", totalValue);
        
        // 按类型统计
        stats.put("typeStats", countByAssetType(caseId));
        
        // 按状态统计
        stats.put("statusStats", countByStatus(caseId));
        
        return stats;
    }
}
